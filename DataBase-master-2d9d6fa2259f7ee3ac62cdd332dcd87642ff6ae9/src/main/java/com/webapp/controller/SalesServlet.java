package com.webapp.controller;

import com.webapp.dao.ProductDAO;
import com.webapp.dao.SalesDAO;
import com.webapp.entity.Product;
import com.webapp.entity.Salestable;
import com.webapp.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet("/sales")
public class SalesServlet extends HttpServlet {
    private SalesDAO salesDAO;
    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        salesDAO = new SalesDAO();
        productDAO = new ProductDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");

        String action = request.getParameter("action");
        if ("delete".equals(action)) {
            deleteSale(request, response, user);
        } else if ("getDetail".equals(action)) {
            getSaleDetail(request, response, user);
        } else {
            listSales(request, response, user);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

    /**
     * 列出销售记录
     */
    private void listSales(HttpServletRequest request, HttpServletResponse response, User user) throws ServletException, IOException {
        List<Salestable> sales;

        if ("管理员".equalsIgnoreCase(user.getRole())) {
            // 管理员查看所有销售记录
            sales = salesDAO.getAllSales();
        } else {
            // 普通用户查看自己的销售记录
            sales = salesDAO.getSalesByUsername(user.getUsername());
        }

        // 获取商品信息并添加到销售记录中
        for (Salestable sale : sales) {
            Product product = productDAO.getProductById(sale.getProductId());
            if (product != null) {
                sale.setProductName(product.getName());
            } else {
                sale.setProductName("未知商品");
            }
        }

        request.setAttribute("sales", sales);
        request.getRequestDispatcher("/order/order.jsp").forward(request, response);
    }

    /**
     * 获取销售记录详情
     */
    private void getSaleDetail(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int saleId = Integer.parseInt(request.getParameter("saleId"));

        // 检查用户权限
        Salestable sale = salesDAO.getSaleById(saleId);
        if (sale == null) {
            response.getWriter().write("{\"success\": false, \"message\": \"销售记录不存在\"}");
            return;
        }

        // 管理员可以查看任何记录，普通用户只能查看自己的记录
        if (!"管理员".equalsIgnoreCase(user.getRole()) &&
                !sale.getUsername().equals(user.getUsername())) {
            response.getWriter().write("{\"success\": false, \"message\": \"无权查看此记录\"}");
            return;
        }

        // 获取商品信息
        Product product = productDAO.getProductById(sale.getProductId());
        if (product != null) {
            sale.setProductName(product.getName());
        } else {
            sale.setProductName("未知商品");
        }

        // 格式化日期
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = sale.getsDate() != null ? sale.getsDate().format(formatter) : "未知时间";

        // 构建响应JSON
        String json = String.format(
                "{\"success\": true, \"sale\": {" +
                        "\"saleId\": %d, " +
                        "\"orderId\": %d, " +
                        "\"productName\": \"%s\", " +
                        "\"price\": \"%.2f\", " +
                        "\"number\": %d, " +
                        "\"total\": \"%.2f\", " +
                        "\"username\": \"%s\", " +
                        "\"sDate\": \"%s\"" +
                        "}}",
                sale.getSaleId(),
                sale.getOrderId(),
                sale.getProductName().replace("\"", "\\\""),
                sale.getPrice().doubleValue(),
                sale.getNumber(),
                sale.getTotal().doubleValue(),
                sale.getUsername().replace("\"", "\\\""),
                formattedDate
        );

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(json);
    }

    /**
     * 删除销售记录
     */
    private void deleteSale(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int saleId = Integer.parseInt(request.getParameter("saleId"));

        // 检查用户权限
        Salestable sale = salesDAO.getSaleById(saleId);
        if (sale == null) {
            response.getWriter().write("{\"success\": false, \"message\": \"销售记录不存在\"}");
            return;
        }

        // 管理员可以删除任何记录，普通用户只能删除自己的记录
        if (!"管理员".equalsIgnoreCase(user.getRole()) &&
                !sale.getUsername().equals(user.getUsername())) {
            response.getWriter().write("{\"success\": false, \"message\": \"无权删除此记录\"}");
            return;
        }

        boolean deleted = salesDAO.deleteSale(saleId);
        if (deleted) {
            response.getWriter().write("{\"success\": true, \"message\": \"删除成功\"}");
        } else {
            response.getWriter().write("{\"success\": false, \"message\": \"删除失败\"}");
        }
    }
}