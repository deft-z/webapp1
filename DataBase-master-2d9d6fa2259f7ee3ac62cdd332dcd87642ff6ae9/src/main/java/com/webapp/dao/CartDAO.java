package com.webapp.dao;

import com.webapp.entity.CartItem;
import com.webapp.util.DataSourceUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartDAO implements CartDAOImp {
    private static final String ADD_CART_ITEM_SQL =
            "INSERT INTO shopping_cart (user_id, product_id, quantity, create_time, update_time) VALUES (?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE quantity = VALUES(quantity), update_time = VALUES(update_time)";
    private static final String GET_CART_SQL =
            "SELECT id, user_id, product_id, quantity, create_time, update_time FROM shopping_cart WHERE user_id = ? order by create_time desc";
    private static final String UPDATE_CART_ITEM_SQL =
            "UPDATE shopping_cart SET quantity = ?, update_time = ? WHERE user_id = ? AND product_id = ?";
    private static final String DELETE_CART_ITEM_SQL =
            "DELETE FROM shopping_cart WHERE user_id = ? AND product_id = ?";
    private static final String CLEAR_CART_SQL =
            "DELETE FROM shopping_cart WHERE user_id = ?";
    private static final String GET_CART_ITEM_SQL =
            "SELECT id, user_id, product_id, quantity, create_time, update_time FROM shopping_cart WHERE user_id = ? AND product_id = ?";

    @Override
    public boolean addOrUpdateCartItem(CartItem cartItem) {
        if (cartItem == null || cartItem.getUserId() == null || cartItem.getProductId() == null) {
            return false;
        }

        CartItem existing = getCartItem(cartItem.getUserId(), cartItem.getProductId());

        if (existing != null) {
            return updateCartItem(cartItem.getUserId(), cartItem.getProductId(),
                    existing.getQuantity() + cartItem.getQuantity());
        } else {
            return addCartItem(cartItem);
        }
    }

    @Override
    public boolean addCartItem(CartItem cartItem) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(ADD_CART_ITEM_SQL)) {
            ps.setInt(1, cartItem.getUserId());
            ps.setInt(2, cartItem.getProductId());
            ps.setInt(3, cartItem.getQuantity());
            ps.setLong(4, System.currentTimeMillis());
            ps.setLong(5, System.currentTimeMillis());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Map<Integer, Integer> getCart(Integer userId) {
        Map<Integer, Integer> cart = new LinkedHashMap<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_CART_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int productId = rs.getInt("product_id");
                    int quantity = rs.getInt("quantity");
                    cart.put(productId, quantity);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cart;
    }

    @Override
    public CartItem getCartItem(Integer userId, Integer productId) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_CART_ITEM_SQL)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    CartItem item = new CartItem();
                    item.setId(rs.getInt("id"));
                    item.setUserId(rs.getInt("user_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setCreateTime(rs.getLong("create_time"));
                    item.setUpdateTime(rs.getLong("update_time"));
                    return item;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean updateCartItem(Integer userId, Integer productId, Integer quantity) {
        if (quantity <= 0) {
            return deleteCartItem(userId, productId);
        }

        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_CART_ITEM_SQL)) {
            ps.setInt(1, quantity);
            ps.setLong(2, System.currentTimeMillis());
            ps.setInt(3, userId);
            ps.setInt(4, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteCartItem(Integer userId, Integer productId) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_CART_ITEM_SQL)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean clearCart(Integer userId) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(CLEAR_CART_SQL)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<CartItem> getCartItems(Integer userId) {
        List<CartItem> items = new ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_CART_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartItem item = new CartItem();
                    item.setId(rs.getInt("id"));
                    item.setUserId(rs.getInt("user_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setCreateTime(rs.getLong("create_time"));
                    item.setUpdateTime(rs.getLong("update_time"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
}