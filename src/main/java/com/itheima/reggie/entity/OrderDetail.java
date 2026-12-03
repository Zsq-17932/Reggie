package com.itheima.reggie.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单明细
 */
@Data
public class OrderDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /** 名称 */
    private String name;

    /** 图片 */
    private String image;

    /** 订单 id */
    private Long orderId;

    /** 菜品 id */
    private Long dishId;

    /** 套餐 id */
    private Long setmealId;

    /** 口味 */
    private String dishFlavor;

    /** 数量 */
    private Integer number;

    /** 金额 */
    private BigDecimal amount;
}
