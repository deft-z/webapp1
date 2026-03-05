package com.webapp.dao;

import com.webapp.util.DataSourceUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {
    private static final String GET_DAILY_SALES_AMOUNT_SQL =
            "SELECT DATE(s_date) as date, SUM(total) as amount " +
                    "FROM salestable " +
                    "WHERE s_date BETWEEN ? AND ? " +
                    "GROUP BY DATE(s_date) " +
                    "ORDER BY DATE(s_date)";

    private static final String GET_TOP_SELLING_PRODUCTS_SQL =
            "SELECT i.product_name as product_name, SUM(s.number) as qty " +
                    "FROM salestable s " +
                    "JOIN inventorytable i ON s.product_id = i.product_id " +
                    "WHERE s.s_date BETWEEN ? AND ? " +
                    "GROUP BY i.product_id, i.product_name " +
                    "ORDER BY qty DESC LIMIT 10";

    /**
     * 获取指定时间范围内的每日销售额统计
     */
    public List<Map<String, Object>> getDailySalesAmount(String startTime, String endTime) {
        List<Map<String, Object>> result = new ArrayList<>();

        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_DAILY_SALES_AMOUNT_SQL)) {

            ps.setString(1, startTime);
            ps.setString(2, endTime);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> record = new HashMap<>();
                    record.put("date", rs.getString("date"));
                    record.put("amount", rs.getBigDecimal("amount"));
                    result.add(record);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取指定时间范围内的畅销商品统计（按销售数量）
     */
    public List<Map<String, Object>> getTopSellingProducts(String startTime, String endTime) {
        List<Map<String, Object>> result = new ArrayList<>();

        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_TOP_SELLING_PRODUCTS_SQL)) {

            ps.setString(1, startTime);
            ps.setString(2, endTime);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> record = new HashMap<>();
                    record.put("product_name", rs.getString("product_name"));
                    record.put("qty", rs.getInt("qty"));
                    result.add(record);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}