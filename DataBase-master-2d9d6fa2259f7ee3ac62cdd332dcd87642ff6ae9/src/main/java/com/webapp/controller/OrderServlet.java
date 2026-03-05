package com.webapp.controller;

import com.webapp.dao.OrderDAO;
import com.webapp.dao.ProductDAO;
import com.webapp.dao.SalesDAO;
import com.webapp.entity.Order;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {
    private OrderDAO orderDAO;
    private SalesDAO salesDAO;
    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        orderDAO = new OrderDAO();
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

        if ("detail".equals(action)) {
            viewOrderDetail(request, response, user);
        } else {
            viewUserOrders(request, response, user);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 禁用缓存
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"success\": false, \"message\": \"未登录\"}");
            return;
        }

        User user = (User) session.getAttribute("user");
        String action = request.getParameter("action");
        
        if ("delete".equals(action)) {
            deleteOrder(request, response, user);
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\": false, \"message\": \"无效的操作\"}");
        }
    }

    /**
     * 查看用户所有订单
     */
    private void viewUserOrders(HttpServletRequest request, HttpServletResponse response, User user) throws ServletException, IOException {
        List<Order> orders = orderDAO.getUserOrders(user.getId());

        // 将LocalDateTime转换为格式化字符串
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<String> formattedDates = new ArrayList<>();
        for (Order order : orders) {
            formattedDates.add(order.getCreatedTime().format(formatter));
        }

        request.setAttribute("orders", orders);
        request.setAttribute("formattedDates", formattedDates);
        request.getRequestDispatcher("/shopping/user_orders.jsp").forward(request, response);
    }

    /**
     * 查看订单详情
     */
    private void viewOrderDetail(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int orderId = Integer.parseInt(request.getParameter("orderId"));
        Order order = orderDAO.getOrderById(orderId);

        // 验证订单属于当前用户
        if (order == null || !order.getUserId().equals(user.getId())) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\": false, \"message\": \"订单不存在或无权访问\"}");
            return;
        }

        // 获取订单的销售记录
        List<Salestable> sales = salesDAO.getSalesByOrderId(orderId);

        // 构建订单详情数据
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder json = new StringBuilder("{\"success\": true, \"order\": {");
        json.append("\"orderId\": ").append(order.getOrderId()).append(", ");
        json.append("\"totalAmount\": \"¥ ").append(String.format("%.2f", order.getTotalAmount())).append("\", ");
        json.append("\"paymentMethod\": \"").append(getPaymentMethodName(order.getPaymentMethod())).append("\", ");
        json.append("\"createdTime\": \"").append(order.getCreatedTime().format(formatter)).append("\", ");
        json.append("\"items\": [");

        for (int i = 0; i < sales.size(); i++) {
            Salestable sale = sales.get(i);
            Product product = productDAO.getProductById(sale.getProductId());

            if (i > 0) json.append(", ");
            json.append("{");
            json.append("\"productName\": \"").append(product != null ? product.getName() : "未知商品").append("\", ");
            json.append("\"quantity\": ").append(sale.getNumber()).append(", ");
            json.append("\"price\": \"¥ ").append(String.format("%.2f", sale.getPrice())).append("\", ");
            json.append("\"total\": \"¥ ").append(String.format("%.2f", sale.getTotal())).append("\"");
            json.append("}");
        }

        json.append("]}}");

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(json.toString());
    }

    /**
     * 删除订单（软删除，将view字段设置为0）
     */
    private void deleteOrder(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int orderId = Integer.parseInt(request.getParameter("orderId"));
        
        // 首先验证订单是否属于当前用户
        Order order = orderDAO.getOrderById(orderId);
        if (order == null || !order.getUserId().equals(user.getId())) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\": false, \"message\": \"订单不存在或无权删除\"}");
            return;
        }
        
        // 执行软删除操作
        boolean success = orderDAO.deleteOrder(orderId, user.getId());
        
        response.setContentType("application/json;charset=UTF-8");
        if (success) {
            response.getWriter().write("{\"success\": true, \"message\": \"订单删除成功\"}");
        } else {
            response.getWriter().write("{\"success\": false, \"message\": \"订单删除失败\"}");
        }
    }
    
    /**
     * 获取支付方式的中文名称
     */
    private String getPaymentMethodName(String method) {
        switch (method) {
            case "alipay":
                return "支付宝支付";
            case "wechat":
                return "微信支付";
            case "unionpay":
                return "银联卡支付";
            default:
                return method;
        }
    }
}