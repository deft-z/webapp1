package com.webapp.dao;

import com.webapp.entity.Salestable;
import com.webapp.util.DataSourceUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {
    private static final String ADD_SALE_SQL =
            "INSERT INTO salestable (order_id, product_id, number, price, total, username, s_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String GET_SALES_BY_ORDER_SQL =
            "SELECT * FROM salestable WHERE order_id = ?";
    private static final String GET_ALL_SALES_SQL =
            "SELECT * FROM salestable ORDER BY s_date DESC";
    private static final String GET_SALES_BY_USERNAME_SQL =
            "SELECT * FROM salestable WHERE username = ? ORDER BY s_date DESC";
    private static final String GET_SALE_BY_ID_SQL =
            "SELECT * FROM salestable WHERE sale_id = ?";
    private static final String DELETE_SALE_SQL =
            "DELETE FROM salestable WHERE sale_id = ?";

    /**
     * 添加销售订单
     */
    public boolean addSale(Salestable sale) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(ADD_SALE_SQL)) {
            ps.setObject(1, sale.getOrderId());
            ps.setInt(2, sale.getProductId());
            ps.setInt(3, sale.getNumber());
            ps.setBigDecimal(4, sale.getPrice());
            ps.setBigDecimal(5, sale.getTotal());
            ps.setString(6, sale.getUsername());
            ps.setObject(7, sale.getsDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 批量添加销售订单
     */
    public boolean addSaleBatch(List<Salestable> sales) {
        if (sales == null || sales.isEmpty()) {
            return false;
        }

        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(ADD_SALE_SQL)) {
            conn.setAutoCommit(false);

            for (Salestable sale : sales) {
                ps.setObject(1, sale.getOrderId());
                ps.setInt(2, sale.getProductId());
                ps.setInt(3, sale.getNumber());
                ps.setBigDecimal(4, sale.getPrice());
                ps.setBigDecimal(5, sale.getTotal());
                ps.setString(6, sale.getUsername());
                ps.setObject(7, sale.getsDate());
                ps.addBatch();
            }

            ps.executeBatch();
            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 根据订单ID查询销售记录
     * @param orderId 订单ID
     * @return 销售记录列表
     */
    public List<Salestable> getSalesByOrderId(int orderId) {
        List<Salestable> sales = new ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_SALES_BY_ORDER_SQL)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Salestable sale = new Salestable();
                    sale.setSaleId(rs.getInt("sale_id"));
                    sale.setOrderId(rs.getInt("order_id"));
                    sale.setProductId(rs.getInt("product_id"));
                    sale.setNumber(rs.getInt("number"));
                    sale.setPrice(rs.getBigDecimal("price"));
                    sale.setTotal(rs.getBigDecimal("total"));
                    sale.setUsername(rs.getString("username"));
                    sale.setsDate(rs.getObject("s_date", java.time.LocalDateTime.class));
                    sales.add(sale);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sales;
    }

    /**
     * 获取所有销售记录
     * @return 销售记录列表
     */
    public List<Salestable> getAllSales() {
        List<Salestable> sales = new ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_ALL_SALES_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Salestable sale = new Salestable();
                sale.setSaleId(rs.getInt("sale_id"));
                sale.setOrderId(rs.getInt("order_id"));
                sale.setProductId(rs.getInt("product_id"));
                sale.setNumber(rs.getInt("number"));
                sale.setPrice(rs.getBigDecimal("price"));
                sale.setTotal(rs.getBigDecimal("total"));
                sale.setUsername(rs.getString("username"));
                sale.setsDate(rs.getObject("s_date", java.time.LocalDateTime.class));
                sales.add(sale);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sales;
    }

    /**
     * 根据用户名查询销售记录
     * @param username 用户名
     * @return 销售记录列表
     */
    public List<Salestable> getSalesByUsername(String username) {
        List<Salestable> sales = new ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_SALES_BY_USERNAME_SQL)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Salestable sale = new Salestable();
                    sale.setSaleId(rs.getInt("sale_id"));
                    sale.setOrderId(rs.getInt("order_id"));
                    sale.setProductId(rs.getInt("product_id"));
                    sale.setNumber(rs.getInt("number"));
                    sale.setPrice(rs.getBigDecimal("price"));
                    sale.setTotal(rs.getBigDecimal("total"));
                    sale.setUsername(rs.getString("username"));
                    sale.setsDate(rs.getObject("s_date", java.time.LocalDateTime.class));
                    sales.add(sale);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sales;
    }

    /**
     * 根据ID获取销售记录
     * @param saleId 销售记录ID
     * @return 销售记录
     */
    public Salestable getSaleById(int saleId) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_SALE_BY_ID_SQL)) {
            ps.setInt(1, saleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Salestable sale = new Salestable();
                    sale.setSaleId(rs.getInt("sale_id"));
                    sale.setOrderId(rs.getInt("order_id"));
                    sale.setProductId(rs.getInt("product_id"));
                    sale.setNumber(rs.getInt("number"));
                    sale.setPrice(rs.getBigDecimal("price"));
                    sale.setTotal(rs.getBigDecimal("total"));
                    sale.setUsername(rs.getString("username"));
                    sale.setsDate(rs.getObject("s_date", java.time.LocalDateTime.class));
                    return sale;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 删除销售记录
     * @param saleId 销售记录ID
     * @return 是否删除成功
     */
    public boolean deleteSale(int saleId) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SALE_SQL)) {
            ps.setInt(1, saleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}