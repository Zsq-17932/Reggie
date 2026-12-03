package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.dto.OrdersDto;
import com.itheima.reggie.entity.Orders;

import java.time.LocalDateTime;

/**
 * 订单 Service 接口
 */
public interface OrderService extends IService<Orders> {

    /**
     * 订单分页查询（含订单明细）
     *
     * @param page      页码
     * @param pageSize  每页条数
     * @param number    订单号（模糊）
     * @param beginTime 下单开始时间
     * @param endTime   下单结束时间
     */
    Page<OrdersDto> page(int page, int pageSize, String number, LocalDateTime beginTime, LocalDateTime endTime);

    /**
     * 用户下单：把购物车数据组装成订单和订单明细，并清空购物车
     */
    void submit(Orders orders);

    /**
     * 用户端查询自己的订单（分页）
     */
    Page<OrdersDto> userPage(int page, int pageSize);
}
