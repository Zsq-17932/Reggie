package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.reggie.common.R;
import com.itheima.reggie.dto.OrdersDto;
import com.itheima.reggie.entity.Orders;
import com.itheima.reggie.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 订单管理（管理端订单明细）
 */
@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 订单分页查询（可按订单号、下单时间范围过滤）
     */
    @GetMapping("/page")
    public R<Page<OrdersDto>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String number,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime beginTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        log.info("订单分页查询：page={}, pageSize={}, number={}, begin={}, end={}", page, pageSize, number, beginTime, endTime);
        return R.success(orderService.page(page, pageSize, number, beginTime, endTime));
    }

    /**
     * 用户下单
     * 请求体：{"addressBookId":"xxx","remark":"少放辣","payMethod":1}
     */
    @PostMapping("/submit")
    public R<String> submit(@RequestBody Orders orders) {
        log.info("用户下单：{}", orders);
        orderService.submit(orders);
        return R.success("下单成功");
    }

    /**
     * 用户端查询自己的订单
     */
    @GetMapping("/userPage")
    public R<Page<OrdersDto>> userPage(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "5") int pageSize) {
        return R.success(orderService.userPage(page, pageSize));
    }

    /**
     * 修改订单状态：2 待派送 -> 3 已派送 -> 4 已完成
     */
    @PutMapping
    public R<String> update(@RequestBody Orders orders) {
        log.info("修改订单状态：{}", orders);
        if (orders.getStatus() != null && orders.getStatus() == 3) {
            // 派送时记录送达时间（示例逻辑）
            orders.setDeliveryTime(LocalDateTime.now());
        }
        orderService.updateById(orders);
        return R.success("订单状态修改成功");
    }
}
