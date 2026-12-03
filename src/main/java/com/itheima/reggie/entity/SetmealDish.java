package com.itheima.reggie.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 套餐菜品关系
 */
@Data
public class SetmealDish implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /** 套餐 id */
    private Long setmealId;

    /** 菜品 id */
    private Long dishId;

    /** 菜品名称（冗余字段） */
    private String name;

    /** 菜品原价（冗余字段） */
    private BigDecimal price;

    /** 份数 */
    private Integer copies;
}
