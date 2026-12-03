package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.CustomException;
import com.itheima.reggie.dto.OrdersDto;
import com.itheima.reggie.entity.AddressBook;
import com.itheima.reggie.entity.OrderDetail;
import com.itheima.reggie.entity.Orders;
import com.itheima.reggie.entity.ShoppingCart;
import com.itheima.reggie.entity.User;
import com.itheima.reggie.mapper.OrderMapper;
import com.itheima.reggie.service.AddressBookService;
import com.itheima.reggie.service.OrderDetailService;
import com.itheima.reggie.service.OrderService;
import com.itheima.reggie.service.ShoppingCartService;
import com.itheima.reggie.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单 Service 实现类
 */
@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Orders> implements OrderService {

    @Autowired
    private OrderDetailService orderDetailService;

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private AddressBookService addressBookService;

    @Autowired
    private UserService userService;

    @Override
    public Page<OrdersDto> page(int page, int pageSize, String number,
                                LocalDateTime beginTime, LocalDateTime endTime) {
        // 1. 分页查询订单基本信息，按下单时间倒序
        Page<Orders> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(number), Orders::getNumber, number);
        queryWrapper.ge(beginTime != null, Orders::getOrderTime, beginTime);
        queryWrapper.le(endTime != null, Orders::getOrderTime, endTime);
        queryWrapper.orderByDesc(Orders::getOrderTime);
        this.page(pageInfo, queryWrapper);

        // 2. 把每条订单转成 OrdersDto，并填入订单明细
        Page<OrdersDto> dtoPage = new Page<>();
        BeanUtils.copyProperties(pageInfo, dtoPage, "records");

        List<OrdersDto> records = pageInfo.getRecords().stream().map(order -> {
            OrdersDto dto = new OrdersDto();
            BeanUtils.copyProperties(order, dto);

            LambdaQueryWrapper<OrderDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(OrderDetail::getOrderId, order.getId());
            dto.setOrderDetails(orderDetailService.list(detailWrapper));

            dto.setUserNameDisplay(order.getUserName() != null ? order.getUserName() : order.getConsignee());
            return dto;
        }).collect(Collectors.toList());

        dtoPage.setRecords(records);
        return dtoPage;
    }

    /**
     * 用户下单
     * <p>
     * 步骤：查购物车 -> 查地址 -> 组装订单 -> 保存订单明细 -> 清空购物车（整体在一个事务里）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Orders orders) {
        Long userId = BaseContext.getCurrentId();

        // 1. 查询当前用户购物车数据
        List<ShoppingCart> shoppingCarts = shoppingCartService.listByCurrentUser();
        if (shoppingCarts == null || shoppingCarts.isEmpty()) {
            throw new CustomException("购物车为空，不能下单");
        }

        // 2. 查询地址信息
        AddressBook addressBook = addressBookService.getById(orders.getAddressBookId());
        if (addressBook == null) {
            throw new CustomException("地址信息有误，不能下单");
        }

        // 3. 查询用户信息
        User user = userService.getById(userId);

        // 4. 生成订单号（用 MyBatis-Plus 的雪花算法 id 工具）
        long orderId = IdWorker.getId();

        // 5. 计算订单总金额 = 购物车每条 单价 × 数量 之和
        BigDecimal amount = shoppingCarts.stream()
                .map(item -> item.getAmount().multiply(new BigDecimal(item.getNumber())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 6. 组装订单主表数据
        orders.setId(orderId);
        orders.setNumber(String.valueOf(orderId));
        // 演示项目不接真实支付，直接置为「待派送」
        orders.setStatus(Orders.TO_BE_CONFIRMED);
        orders.setUserId(userId);
        orders.setOrderTime(LocalDateTime.now());
        orders.setCheckoutTime(LocalDateTime.now());
        orders.setPayStatus(Orders.PAID);
        if (orders.getPayMethod() == null) {
            orders.setPayMethod(1);
        }
        orders.setAmount(amount);
        orders.setPackAmount(0);
        orders.setUserName(user != null ? user.getName() : null);
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setAddress(buildAddress(addressBook));
        this.save(orders);

        // 7. 把购物车数据复制成订单明细
        List<OrderDetail> orderDetails = shoppingCarts.stream().map(item -> {
            OrderDetail detail = new OrderDetail();
            detail.setName(item.getName());
            detail.setImage(item.getImage());
            detail.setOrderId(orderId);
            detail.setDishId(item.getDishId());
            detail.setSetmealId(item.getSetmealId());
            detail.setDishFlavor(item.getDishFlavor());
            detail.setNumber(item.getNumber());
            detail.setAmount(item.getAmount());
            return detail;
        }).collect(Collectors.toList());
        orderDetailService.saveBatch(orderDetails);

        // 8. 清空购物车
        shoppingCartService.clean();
    }

    /**
     * 拼接完整收货地址
     */
    private String buildAddress(AddressBook addressBook) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.hasText(addressBook.getProvinceName())) {
            sb.append(addressBook.getProvinceName());
        }
        if (StringUtils.hasText(addressBook.getCityName())) {
            sb.append(addressBook.getCityName());
        }
        if (StringUtils.hasText(addressBook.getDistrictName())) {
            sb.append(addressBook.getDistrictName());
        }
        if (StringUtils.hasText(addressBook.getDetail())) {
            sb.append(addressBook.getDetail());
        }
        return sb.toString();
    }

    /**
     * 用户端查询自己的订单
     */
    @Override
    public Page<OrdersDto> userPage(int page, int pageSize) {
        Long userId = BaseContext.getCurrentId();

        Page<Orders> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getUserId, userId);
        queryWrapper.orderByDesc(Orders::getOrderTime);
        this.page(pageInfo, queryWrapper);

        Page<OrdersDto> dtoPage = new Page<>();
        BeanUtils.copyProperties(pageInfo, dtoPage, "records");

        List<OrdersDto> records = pageInfo.getRecords().stream().map(order -> {
            OrdersDto dto = new OrdersDto();
            BeanUtils.copyProperties(order, dto);
            LambdaQueryWrapper<OrderDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(OrderDetail::getOrderId, order.getId());
            dto.setOrderDetails(orderDetailService.list(detailWrapper));
            return dto;
        }).collect(Collectors.toList());

        dtoPage.setRecords(records);
        return dtoPage;
    }
}
