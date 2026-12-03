package com.itheima.reggie.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单
 */
@Data
public class Orders implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单状态：1 待付款 2 待派送 3 已派送 4 已完成 5 已取消 */
    public static final Integer PENDING_PAYMENT = 1;
    public static final Integer TO_BE_CONFIRMED = 2;
    public static final Integer CONFIRMED = 3;
    public static final Integer COMPLETED = 4;
    public static final Integer CANCELLED = 5;

    /** 支付状态：0 未支付 1 已支付 */
    public static final Integer UN_PAID = 0;
    public static final Integer PAID = 1;

    private Long id;

    /** 订单号 */
    private String number;

    /** 订单状态 1待付款 2待派送 3已派送 4已完成 5已取消 */
    private Integer status;

    /** 下单用户 id */
    private Long userId;

    /** 地址 id */
    private Long addressBookId;

    /** 下单时间 */
    private LocalDateTime orderTime;

    /** 结账时间 */
    private LocalDateTime checkoutTime;

    /** 支付方式 1微信 2支付宝 */
    private Integer payMethod;

    /** 支付状态 0未支付 1已支付 */
    private Integer payStatus;

    /** 实收金额 */
    private BigDecimal amount;

    /** 备注 */
    private String remark;

    private String phone;

    private String address;

    private String userName;

    private String consignee;

    /** 订单取消原因 */
    private String cancelReason;

    /** 订单拒绝原因 */
    private String rejectionReason;

    /** 订单取消时间 */
    private LocalDateTime cancelTime;

    /** 预计送达时间 */
    private LocalDateTime estimatedDeliveryTime;

    /** 配送状态 1立即送出 0选择具体时间 */
    private Integer deliveryStatus;

    /** 送达时间 */
    private LocalDateTime deliveryTime;

    /** 打包费 */
    private Integer packAmount;

    /** 餐具数量 */
    private Integer tablewareNumber;

    /** 餐具数量状态 1按餐量提供 0选择具体数量 */
    private Integer tablewareStatus;
}
