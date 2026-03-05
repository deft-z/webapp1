package com.webapp.controller;

import com.webapp.dao.ProductDAO;
import com.webapp.entity.Product;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {
    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "list":
            default:
                listProducts(request, response);
                break;
            case "edit":
                showEditForm(request, response);
                break;
            case "delete":
                deleteProduct(request, response);
                break;
            case "search":
                searchProducts(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "update":
                updateProduct(request, response);
                break;
            case "create":
                createProduct(request, response);
                break;
            default:
                listProducts(request, response);
                break;
        }
    }

    private void listProducts(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        com.webapp.entity.User user = (com.webapp.entity.User) request.getSession().getAttribute("user");
        String source = request.getParameter("source");
        boolean isFromUserInterface = "user".equals(source);
        boolean isFromAdminInterface = "admin".equals(source);
        boolean isAdminUser = user != null && "管理员".equalsIgnoreCase(user.getRole());
        
        List<Product> products;
        int totalCount = productDAO.getTotalProductCount();
        int totalPages = 1;
        int currentPageNum = 1;
        
        // 管理员界面显示所有商品，不分页；用户界面使用分页
        if (isFromAdminInterface || isAdminUser) {
            // 管理员界面：显示所有商品
            products = productDAO.getAllProducts();
        } else {
            // 用户界面：使用分页
            int page = 1;
            int pageSize = 15; // 每页显示15个商品
            
            try {
                String pageParam = request.getParameter("page");
                if (pageParam != null && !pageParam.isEmpty()) {
                    page = Integer.parseInt(pageParam);
                    if (page < 1) page = 1;
                }
            } catch (NumberFormatException e) {
                page = 1;
            }
            
            int offset = (page - 1) * pageSize;
            products = productDAO.getProductsPage(offset, pageSize);
            totalPages = (int) Math.ceil((double) totalCount / pageSize);
            currentPageNum = page;
        }

        request.setAttribute("products", products);
        request.setAttribute("currentPageNum", currentPageNum);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalCount", totalCount);

        // 如果明确指定了来源，按照来源判断
        if (isFromUserInterface) {
            request.getRequestDispatcher("/user/user_products.jsp").forward(request, response);
        } else if (isFromAdminInterface) {
            request.getRequestDispatcher("/product/product.jsp").forward(request, response);
        } else {
            // 如果没有指定来源，根据用户角色判断
            if (isAdminUser) {
                request.getRequestDispatcher("/product/product.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/user/user_products.jsp").forward(request, response);
            }
        }
    }

    private void searchProducts(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String keyword = request.getParameter("keyword");

        // 分页参数
        int page = 1;
        int pageSize = 15; // 每页显示15个商品

        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isEmpty()) {
                page = Integer.parseInt(pageParam);
                if (page < 1) page = 1;
            }
        } catch (NumberFormatException e) {
            page = 1;
        }

        int offset = (page - 1) * pageSize;

        List<Product> products;
        int totalCount;

        if (keyword != null && !keyword.trim().isEmpty()) {
            products = productDAO.searchProductsPage(keyword.trim(), offset, pageSize);
            totalCount = productDAO.getTotalProductCountByName(keyword.trim());
        } else {
            products = productDAO.getProductsPage(offset, pageSize);
            totalCount = productDAO.getTotalProductCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        request.setAttribute("products", products);
        request.setAttribute("keyword", keyword);
        request.setAttribute("currentPageNum", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalCount", totalCount);

        com.webapp.entity.User user = (com.webapp.entity.User) request.getSession().getAttribute("user");
        String source = request.getParameter("source");
        boolean isFromUserInterface = "user".equals(source);
        boolean isFromAdminInterface = "admin".equals(source);
        boolean isAdminUser = user != null && "管理员".equalsIgnoreCase(user.getRole());

        // 如果明确指定了来源，按照来源判断
        if (isFromUserInterface) {
            request.getRequestDispatcher("/user/user_products.jsp").forward(request, response);
        } else if (isFromAdminInterface) {
            request.getRequestDispatcher("/product/product.jsp").forward(request, response);
        } else {
            // 如果没有指定来源，根据用户角色判断
            if (isAdminUser) {
                request.getRequestDispatcher("/product/product.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/user/user_products.jsp").forward(request, response);
            }
        }
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        Product existingProduct = productDAO.getProductById(id);
        if (existingProduct != null) {
            request.setAttribute("product", existingProduct);
            request.getRequestDispatcher("/product/edit-product.jsp").forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/products?t=" + System.currentTimeMillis());
        }
    }

    private void deleteProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        productDAO.deleteProduct(id);
        // 添加时间戳参数，防止浏览器缓存
        response.sendRedirect(request.getContextPath() + "/products?t=" + System.currentTimeMillis());
    }

    private void updateProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        int number = Integer.parseInt(request.getParameter("number"));
        double price = Double.parseDouble(request.getParameter("price"));

        Product product = new Product(id, name, number, price);
        boolean updated = productDAO.updateProduct(product);

        // 添加时间戳参数，确保页面刷新
        response.sendRedirect(request.getContextPath() + "/products?t=" + System.currentTimeMillis());
    }

    private void createProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String name = request.getParameter("name");
        int number = Integer.parseInt(request.getParameter("number"));
        double price = Double.parseDouble(request.getParameter("price"));

        Product product = new Product();
        product.setName(name);
        product.setNumber(number);
        product.setPrice(price);

        productDAO.addProduct(product);

        // 添加时间戳参数，防止浏览器缓存
        response.sendRedirect(request.getContextPath() + "/products?t=" + System.currentTimeMillis());
    }
}