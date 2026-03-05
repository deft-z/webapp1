package com.webapp.dao;

import com.webapp.entity.Product;
import com.webapp.util.DataSourceUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO implements ProductDAOImp {

    private static final String SELECT_ALL_PRODUCTS = "SELECT * FROM inventorytable";
    private static final String SELECT_PRODUCT_BY_ID = "SELECT * FROM inventorytable WHERE product_id = ?";
    private static final String INSERT_PRODUCT = "INSERT INTO inventorytable (product_name, number, price) VALUES (?, ?, ?)";
    private static final String UPDATE_PRODUCT = "UPDATE inventorytable SET product_name = ?, number = ?, price = ? WHERE product_id = ?";
    private static final String DELETE_PRODUCT = "DELETE FROM inventorytable WHERE product_id = ?";
    private static final String SEARCH_PRODUCTS_BY_NAME = "SELECT * FROM inventorytable WHERE product_name LIKE ?";
    private static final String DECREASE_STOCK = "UPDATE inventorytable SET number = number - ? WHERE product_id = ? AND number >= ?";
    private static final String SELECT_PRODUCTS_PAGE = "SELECT * FROM inventorytable LIMIT ?, ?";
    private static final String COUNT_ALL_PRODUCTS = "SELECT COUNT(*) FROM inventorytable";
    private static final String SEARCH_PRODUCTS_PAGE = "SELECT * FROM inventorytable WHERE product_name LIKE ? LIMIT ?, ?";
    private static final String COUNT_PRODUCTS_BY_NAME = "SELECT COUNT(*) FROM inventorytable WHERE product_name LIKE ?";

    @Override
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_PRODUCTS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Product product = mapRowToProduct(rs);
                products.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public Product getProductById(int id) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_PRODUCT_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToProduct(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean addProduct(Product product) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_PRODUCT)) {

            ps.setString(1, product.getName());
            ps.setInt(2, product.getNumber());
            ps.setDouble(3, product.getPrice());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateProduct(Product product) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PRODUCT)) {

            ps.setString(1, product.getName());
            ps.setInt(2, product.getNumber());
            ps.setDouble(3, product.getPrice());
            ps.setInt(4, product.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteProduct(int id) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_PRODUCT)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 减少商品库存
     * @param productId 商品ID
     * @param quantity 减少的数量
     * @return 是否减少成功
     */
    public boolean decreaseStock(int productId, int quantity) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(DECREASE_STOCK)) {
            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    @Override
    public List<Product> searchProductsByName(String name) {
        List<Product> products = new ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_PRODUCTS_BY_NAME)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("product_id"));
        product.setName(rs.getString("product_name"));
        product.setNumber(rs.getInt("number"));
        product.setPrice(rs.getDouble("price"));
        return product;
    }

    @Override
    public List<Product> getProductsPage(int offset, int limit) {
        List<Product> products = new ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_PRODUCTS_PAGE)) {
            ps.setInt(1, offset);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public int getTotalProductCount() {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL_PRODUCTS);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<Product> searchProductsPage(String name, int offset, int limit) {
        List<Product> products = new ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_PRODUCTS_PAGE)) {
            ps.setString(1, "%" + name + "%");
            ps.setInt(2, offset);
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public int getTotalProductCountByName(String name) {
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_PRODUCTS_BY_NAME)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
