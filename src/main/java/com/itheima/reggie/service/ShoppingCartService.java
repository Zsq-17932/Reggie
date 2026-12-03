package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.entity.ShoppingCart;

import java.util.List;

/**
 * 购物车 Service 接口
 */
public interface ShoppingCartService extends IService<ShoppingCart> {

    /**
     * 添加购物车：同一用户、同一菜品（或套餐）、同一口味，数量 +1；不存在则新增一条
     */
    void add(ShoppingCart shoppingCart);

    /**
     * 减少购物车：数量 -1，减到 0 则删除该条记录
     */
    void sub(ShoppingCart shoppingCart);

    /**
     * 查询当前用户的购物车
     */
    List<ShoppingCart> listByCurrentUser();

    /**
     * 清空当前用户的购物车
     */
    void clean();
}
