package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.reggie.common.R;
import com.itheima.reggie.dto.OrdersDto;
import com.itheima.reggie.entity.Orders;
import com.itheima.reggie.service.OrdersService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 订单（课件 10.3.5 订单明细 + 10.4.5 下单）
 */
@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrdersService ordersService;

    /** 管理端分页查询：订单号、下单时间范围 */
    @GetMapping("/page")
    public R<Page<OrdersDto>> page(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int pageSize,
                                   String number,
                                   @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime beginTime,
                                   @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return R.success(ordersService.pageQuery(page, pageSize, number, beginTime, endTime));
    }

    /** 修改订单状态（接单、派送、完成、取消） */
    @PutMapping
    public R<String> update(@RequestBody Orders orders) {
        log.info("修改订单状态：id={}, status={}", orders.getId(), orders.getStatus());
        ordersService.updateById(orders);
        return R.success("订单状态修改成功");
    }

    /** 用户端：我的订单 */
    @GetMapping("/userPage")
    public R<Page<OrdersDto>> userPage(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       Integer status) {
        return R.success(ordersService.userPage(page, pageSize, status));
    }

    /** 用户端：提交订单 */
    @PostMapping("/submit")
    public R<String> submit(@RequestBody Orders orders) {
        log.info("用户下单：{}", orders);
        ordersService.submit(orders);
        return R.success("下单成功");
    }

    /** 用户端：订单详情 */
    @GetMapping("/detail/{id}")
    public R<OrdersDto> detail(@PathVariable Long id) {
        Page<OrdersDto> page = ordersService.userPage(1, 1000, null);
        return page.getRecords().stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .map(R::success)
                .orElseGet(() -> R.error("订单不存在"));
    }
}
