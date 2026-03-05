package com.webapp.dao;

import com.webapp.entity.Order;
import com.webapp.util.DataSourceUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class OrderDAO {
    private static final String INSERT_ORDER_SQL = 
            "INSERT INTO order_table (user_id, total_amount, payment_method, created_time, view) VALUES (?, ?, ?, ?, ?)";
    private static final String GET_ORDER_BY_ID_SQL = 
            "SELECT * FROM order_table WHERE order_id = ?";
    private static final String GET_USER_ORDERS_SQL = 
            "SELECT * FROM order_table WHERE user_id = ? AND view = 1 ORDER BY created_time DESC";
    private static final String UPDATE_ORDER_VIEW_SQL = 
            "UPDATE order_table SET view = 0 WHERE order_id = ? AND user_id = ?";
    /**
     * 创建订单并返回生成的订单ID
     * @param order 订单对象
     * @return 订单ID，失败返回-1
     */
    public int addOrder(Order order) {
        // 设置默认view值为1（可见）
        if (order.getView() == null) {
            order.setView(1);
        }
        
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_ORDER_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setBigDecimal(2, order.getTotalAmount());
            ps.setString(3, order.getPaymentMethod());
            ps.setObject(4, order.getCreatedTime());
            ps.setInt(5, order.getView());
            
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * 获取用户所有订单
     * @param userId 用户ID
     * @return 订单列表
     */
    public java.util.List<Order> getUserOrders(int userId) {
        java.util.List<Order> orders = new java.util.ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_USER_ORDERS_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setOrderId(rs.getInt("order_id"));
                    order.setUserId(rs.getInt("user_id"));
                    order.setTotalAmount(rs.getBigDecimal("total_amount"));
                    order.setPaymentMethod(rs.getString("payment_method"));
                    order.setCreatedTime(rs.getObject("created_time", java.time.LocalDateTime.class));
                    order.setView(rs.getInt("view"));
                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * 查询订单
     * @param orderId 订单ID
     * @return 订单对象，不存在返回null
     */
    public Order getOrderById(int orderId) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_ORDER_BY_ID_SQL)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = new Order();
                    order.setOrderId(rs.getInt("order_id"));
                    order.setUserId(rs.getInt("user_id"));
                    order.setTotalAmount(rs.getBigDecimal("total_amount"));
                    order.setPaymentMethod(rs.getString("payment_method"));
                    order.setCreatedTime(rs.getObject("created_time", java.time.LocalDateTime.class));
                    order.setView(rs.getInt("view"));
                    return order;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * 软删除订单（将view字段设为0表示不可见）
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 是否更新成功
     */
    public boolean deleteOrder(int orderId, int userId) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_ORDER_VIEW_SQL)) {
            ps.setInt(1, orderId);
            ps.setInt(2, userId);
            
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
