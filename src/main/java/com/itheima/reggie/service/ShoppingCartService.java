package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.entity.ShoppingCart;

public interface ShoppingCartService extends IService<ShoppingCart> {

    /** 添加购物车（同菜品/套餐已存在则数量 +1） */
    void add(ShoppingCart shoppingCart);

    /** 数量 -1，减到 0 时移除 */
    void sub(ShoppingCart shoppingCart);
}
