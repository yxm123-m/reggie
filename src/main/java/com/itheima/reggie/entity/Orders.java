package com.itheima.reggie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
@Data
public class Orders implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单号 */
    private String number;

    /** 订单状态：1待付款 2待接单 3已接单 4派送中 5已完成 6已取消 */
    private Integer status;

    /** 下单用户 id */
    private Long userId;

    /** 地址 id */
    private Long addressBookId;

    /** 下单时间 */
    private LocalDateTime orderTime;

    /** 结账时间 */
    private LocalDateTime checkoutTime;

    /** 支付方式：1微信 2支付宝 */
    private Integer payMethod;

    /** 实收金额 */
    private BigDecimal amount;

    /** 备注 */
    private String remark;

    /** 手机号 */
    private String phone;

    /** 地址 */
    private String address;

    /** 用户姓名 */
    private String userName;

    /** 收货人 */
    private String consignee;

    private String cancelReason;

    private String rejectionReason;

    private LocalDateTime cancelTime;

    private LocalDateTime estimatedDeliveryTime;

    private Integer deliveryStatus;

    private LocalDateTime deliveryTime;

    private Integer packAmount;

    private Integer tablewareNumber;

    private Integer tablewareStatus;
}
