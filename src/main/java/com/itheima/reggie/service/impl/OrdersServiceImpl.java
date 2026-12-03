package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.CustomException;
import com.itheima.reggie.dto.OrdersDto;
import com.itheima.reggie.entity.AddressBook;
import com.itheima.reggie.entity.OrderDetail;
import com.itheima.reggie.entity.Orders;
import com.itheima.reggie.entity.ShoppingCart;
import com.itheima.reggie.mapper.OrderDetailMapper;
import com.itheima.reggie.mapper.OrdersMapper;
import com.itheima.reggie.service.AddressBookService;
import com.itheima.reggie.service.OrdersService;
import com.itheima.reggie.service.ShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单 Service 实现
 */
@Slf4j
@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private AddressBookService addressBookService;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Override
    @Transactional
    public void submit(Orders orders) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new CustomException("用户未登录");
        }

        // 1. 查询当前用户购物车
        LambdaQueryWrapper<ShoppingCart> cartWrapper = new LambdaQueryWrapper<>();
        cartWrapper.eq(ShoppingCart::getUserId, userId);
        List<ShoppingCart> cartList = shoppingCartService.list(cartWrapper);
        if (cartList == null || cartList.isEmpty()) {
            throw new CustomException("购物车数据为空，不能下单");
        }

        // 2. 校验收货地址
        if (orders.getAddressBookId() == null) {
            throw new CustomException("请选择收货地址");
        }
        AddressBook addressBook = addressBookService.getById(orders.getAddressBookId());
        if (addressBook == null) {
            throw new CustomException("收货地址不存在");
        }

        // 3. 计算金额、组装订单
        BigDecimal amount = cartList.stream()
                .map(item -> item.getAmount().multiply(new BigDecimal(item.getNumber())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        orders.setId(null);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        // 简化处理：提交即视为支付成功，进入「待接单」
        orders.setStatus(2);
        orders.setUserId(userId);
        orders.setOrderTime(LocalDateTime.now());
        orders.setCheckoutTime(LocalDateTime.now());
        orders.setAmount(amount);
        orders.setUserName(addressBook.getConsignee());
        orders.setConsignee(addressBook.getConsignee());
        orders.setPhone(addressBook.getPhone());
        orders.setAddress(buildAddress(addressBook));
        orders.setPackAmount(0);
        this.save(orders);

        // 4. 写入订单明细
        for (ShoppingCart cart : cartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, orderDetail);
            orderDetail.setId(null);
            orderDetail.setOrderId(orders.getId());
            orderDetailMapper.insert(orderDetail);
        }

        // 5. 清空购物车
        shoppingCartService.remove(cartWrapper);
    }

    @Override
    public Page<OrdersDto> pageQuery(int page, int pageSize, String number, LocalDateTime begin, LocalDateTime end) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(number), Orders::getNumber, number);
        queryWrapper.gt(begin != null, Orders::getOrderTime, begin);
        queryWrapper.lt(end != null, Orders::getOrderTime, end);
        queryWrapper.orderByDesc(Orders::getOrderTime);

        Page<Orders> pageInfo = new Page<>(page, pageSize);
        this.page(pageInfo, queryWrapper);
        return convert(pageInfo);
    }

    @Override
    public Page<OrdersDto> userPage(int page, int pageSize, Integer status) {
        Long userId = BaseContext.getCurrentId();

        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getUserId, userId);
        queryWrapper.eq(status != null, Orders::getStatus, status);
        queryWrapper.orderByDesc(Orders::getOrderTime);

        Page<Orders> pageInfo = new Page<>(page, pageSize);
        this.page(pageInfo, queryWrapper);
        return convert(pageInfo);
    }

    /** 给订单补充明细数据 */
    private Page<OrdersDto> convert(Page<Orders> pageInfo) {
        Page<OrdersDto> result = new Page<>();
        BeanUtils.copyProperties(pageInfo, result, "records");

        List<OrdersDto> records = new ArrayList<>();
        for (Orders orders : pageInfo.getRecords()) {
            OrdersDto dto = new OrdersDto();
            BeanUtils.copyProperties(orders, dto);

            LambdaQueryWrapper<OrderDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(OrderDetail::getOrderId, orders.getId());
            List<OrderDetail> details = orderDetailMapper.selectList(detailWrapper);
            dto.setOrderDetails(details);
            if (!details.isEmpty()) {
                dto.setSummary(details.get(0).getName() + (details.size() > 1 ? " 等 " + details.size() + " 件商品" : ""));
            }
            records.add(dto);
        }
        result.setRecords(records);
        return result;
    }

    private String buildAddress(AddressBook addressBook) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.hasText(addressBook.getProvinceName())) {
            sb.append(addressBook.getProvinceName());
        }
        if (StringUtils.hasText(addressBook.getCityName())) {
            sb.append(addressBook.getCityName());
        }
        if (StringUtils.hasText(addressBook.getDistrictName())) {
            sb.append(addressBook.getDistrictName());
        }
        if (StringUtils.hasText(addressBook.getDetail())) {
            sb.append(addressBook.getDetail());
        }
        return sb.toString();
    }
}
