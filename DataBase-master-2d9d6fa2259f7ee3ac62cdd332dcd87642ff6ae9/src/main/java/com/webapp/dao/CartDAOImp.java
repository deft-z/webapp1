package com.webapp.dao;

import com.webapp.entity.CartItem;
import java.util.List;
import java.util.Map;

public interface CartDAOImp {
    /**
     * 添加或更新购物车项目
     */
    boolean addOrUpdateCartItem(CartItem cartItem);
    
    /**
     * 添加购物车项目
     */
    boolean addCartItem(CartItem cartItem);
    
    /**
     * 获取用户购物车（返回 Map<productId, quantity>）
     */
    Map<Integer, Integer> getCart(Integer userId);
    
    /**
     * 获取单个购物车项目
     */
    CartItem getCartItem(Integer userId, Integer productId);
    
    /**
     * 更新购物车项目数量
     */
    boolean updateCartItem(Integer userId, Integer productId, Integer quantity);
    
    /**
     * 删除购物车项目
     */
    boolean deleteCartItem(Integer userId, Integer productId);
    
    /**
     * 清空用户购物车
     */
    boolean clearCart(Integer userId);
    
    /**
     * 获取用户所有购物车项目列表
     */
    List<CartItem> getCartItems(Integer userId);
}