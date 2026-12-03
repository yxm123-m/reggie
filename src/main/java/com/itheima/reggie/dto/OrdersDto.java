package com.itheima.reggie.dto;

import com.itheima.reggie.entity.OrderDetail;
import com.itheima.reggie.entity.Orders;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单 DTO：订单 + 订单明细
 */
@Data
public class OrdersDto extends Orders {

    private List<OrderDetail> orderDetails = new ArrayList<>();

    /** 商品概要，例如「水煮鱼 等 2 件」 */
    private String summary;
}
