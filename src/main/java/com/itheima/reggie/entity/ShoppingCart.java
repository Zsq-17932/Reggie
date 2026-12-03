package com.itheima.reggie.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车
 */
@Data
public class ShoppingCart implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /** 商品名称 */
    private String name;

    /** 图片 */
    private String image;

    /** 所属用户 id */
    private Long userId;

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

    private LocalDateTime createTime;
}
