package com.itheima.reggie.dto;

import com.itheima.reggie.entity.OrderDetail;
import com.itheima.reggie.entity.Orders;
import lombok.Data;

import java.util.List;

/**
 * 订单数据传输对象
 * <p>
 * 订单表只存订单的基本信息，页面查看订单时需要连明细一起展示，
 * 所以在 Orders 基础上扩展一个明细列表。
 */
@Data
public class OrdersDto extends Orders {

    /** 订单明细列表 */
    private List<OrderDetail> orderDetails;

    /** 下单用户名（列表展示用） */
    private String userNameDisplay;
}
