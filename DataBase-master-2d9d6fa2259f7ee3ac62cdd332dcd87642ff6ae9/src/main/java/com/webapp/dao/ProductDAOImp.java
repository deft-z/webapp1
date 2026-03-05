package com.webapp.dao;

import com.webapp.entity.Product;

import java.util.List;

public interface ProductDAOImp {
    List<Product> getAllProducts();
    Product getProductById(int id);
    boolean addProduct(Product product);
    boolean updateProduct(Product product);
    boolean deleteProduct(int id);
    List<Product> searchProductsByName(String name);
    List<Product> getProductsPage(int offset, int limit);
    int getTotalProductCount();
    List<Product> searchProductsPage(String name, int offset, int limit);
    int getTotalProductCountByName(String name);
}
