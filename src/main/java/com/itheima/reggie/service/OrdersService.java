package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.dto.OrdersDto;
import com.itheima.reggie.entity.Orders;

import java.time.LocalDateTime;

public interface OrdersService extends IService<Orders> {

    /** 用户下单 */
    void submit(Orders orders);

    /** 管理端订单分页（可按订单号、时间范围过滤） */
    Page<OrdersDto> pageQuery(int page, int pageSize, String number, LocalDateTime begin, LocalDateTime end);

    /** 用户端我的订单 */
    Page<OrdersDto> userPage(int page, int pageSize, Integer status);
}
