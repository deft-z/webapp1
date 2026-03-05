package com.webapp.controller;

import com.webapp.dao.CartDAO;
import com.webapp.dao.OrderDAO;
import com.webapp.dao.ProductDAO;
import com.webapp.dao.SalesDAO;
import com.webapp.entity.CartItem;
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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private ProductDAO productDAO;
    private CartDAO cartDAO;
    private SalesDAO salesDAO;
    private OrderDAO orderDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAO();
        cartDAO = new CartDAO();
        salesDAO = new SalesDAO();
        orderDAO = new OrderDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 禁用缓存
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");
        if (action == null) {
            action = "view";
        }

        switch (action) {
            case "add":
                addToCart(request, response);
                break;
            case "remove":
                removeFromCart(request, response);
                break;
            case "update":
                updateQuantity(request, response);
                break;
            case "save":
                ajaxSaveCart(request, response);
                break;
            case "checkStock":
                checkCartStock(request, response);
                break;
            case "checkout":
                checkout(request, response);
                break;
            case "view":
            default:
                viewCart(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

    private void addToCart(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        int productId = Integer.parseInt(request.getParameter("productId"));
        HttpSession session = request.getSession();

        // 检查用户是否登录
        if (session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        // 从 Session 获取临时购物车
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> tempCart = (Map<Integer, Integer>) session.getAttribute("tempCart");
        if (tempCart == null) {
            tempCart = new LinkedHashMap<>();
            session.setAttribute("tempCart", tempCart);
        }

        // 增加数量
        tempCart.put(productId, tempCart.getOrDefault(productId, 0) + 1);

        // 修正：使用重定向而非转发，避免刷新时重复提交或加载旧状态
        response.sendRedirect(request.getContextPath() + "/cart");
    }

    private void removeFromCart(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        int productId = Integer.parseInt(request.getParameter("productId"));
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        // 从临时购物车删除
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> tempCart = (Map<Integer, Integer>) session.getAttribute("tempCart");
        if (tempCart != null) {
            tempCart.remove(productId);
        }

        String isAjax = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(isAjax)) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\": true}");
        } else {
            // 转发到购物车界面
            loadCartData(request, response, session);
        }
    }

    private void updateQuantity(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        int productId = Integer.parseInt(request.getParameter("productId"));
        int quantity = Integer.parseInt(request.getParameter("quantity"));
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        // 检查库存限制
        Product product = productDAO.getProductById(productId);
        if (product != null && quantity > product.getNumber()) {
            String isAjax = request.getHeader("X-Requested-With");
            if ("XMLHttpRequest".equals(isAjax)) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\": false, \"message\": \"库存不足\"}");
            } else {
                loadCartData(request, response, session);
            }
            return;
        }

        // 更新临时购物车数量
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> tempCart = (Map<Integer, Integer>) session.getAttribute("tempCart");
        if (tempCart != null) {
            if (quantity <= 0) {
                tempCart.remove(productId);
            } else {
                tempCart.put(productId, quantity);
            }
        }

        String isAjax = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(isAjax)) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\": true}");
        } else {
            // 转发到购物车界面
            loadCartData(request, response, session);
        }
    }

    private void ajaxSaveCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            saveCartToDatabase(session, user);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\": true}");
        } else {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }

    private void checkCartStock(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        response.setContentType("application/json;charset=UTF-8");

        if (session == null || session.getAttribute("user") == null) {
            response.getWriter().write("{\"success\": false, \"message\": \"请先登录\"}");
            return;
        }

        @SuppressWarnings("unchecked")
        Map<Integer, Integer> tempCart = (Map<Integer, Integer>) session.getAttribute("tempCart");

        if (tempCart == null || tempCart.isEmpty()) {
            response.getWriter().write("{\"success\": false, \"message\": \"购物车是空的\"}");
            return;
        }

        for (Map.Entry<Integer, Integer> entry : tempCart.entrySet()) {
            Product product = productDAO.getProductById(entry.getKey());
            if (product == null) continue;

            if (product.getNumber() < entry.getValue()) {
                response.getWriter().write("{\"success\": false, \"insufficient\": true, \"name\": \"" + product.getName() + "\", \"remaining\": " + product.getNumber() + "}");
                return;
            }
        }

        response.getWriter().write("{\"success\": true}");
    }

    /**
     * 处理订单结算
     */
    private void checkout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        response.setContentType("application/json;charset=UTF-8");

        if (session == null || session.getAttribute("user") == null) {
            response.getWriter().write("{\"success\": false, \"message\": \"请先登录\"}");
            return;
        }

        User user = (User) session.getAttribute("user");
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> tempCart = (Map<Integer, Integer>) session.getAttribute("tempCart");

        if (tempCart == null || tempCart.isEmpty()) {
            response.getWriter().write("{\"success\": false, \"message\": \"购物车是空的\"}");
            return;
        }

        // 获取支付方式
        String paymentMethod = request.getParameter("paymentMethod");
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            response.getWriter().write("{\"success\": false, \"message\": \"请选择支付方式\"}");
            return;
        }

        // 计算订单总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Salestable> sales = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : tempCart.entrySet()) {
            Product product = productDAO.getProductById(entry.getKey());
            if (product == null) continue;

            BigDecimal productTotal = BigDecimal.valueOf(product.getPrice() * entry.getValue());
            totalAmount = totalAmount.add(productTotal);

            Salestable sale = new Salestable();
            sale.setProductId(entry.getKey());
            sale.setNumber(entry.getValue());
            sale.setPrice(BigDecimal.valueOf(product.getPrice()));
            sale.setTotal(productTotal);
            sale.setUsername(user.getUsername());
            sale.setsDate(LocalDateTime.now());
            sales.add(sale);
        }

        // 1. 创建订单
        Order order = new Order(user.getId(), totalAmount, paymentMethod);
        int orderId = orderDAO.addOrder(order);

        if (orderId <= 0) {
            response.getWriter().write("{\"success\": false, \"message\": \"订单创建失败\"}");
            return;
        }

        // 2. 为每个订单蔁加订单ID
        for (Salestable sale : sales) {
            sale.setOrderId(orderId);
        }

        // 3. 保存销售订单
        if (salesDAO.addSaleBatch(sales)) {
            // 4. 减少商品库存
            for (Map.Entry<Integer, Integer> entry : tempCart.entrySet()) {
                productDAO.decreaseStock(entry.getKey(), entry.getValue());
            }
            // 5. 清空购物车
            tempCart.clear();
            cartDAO.clearCart(user.getId());
            response.getWriter().write("{\"success\": true}");
        } else {
            response.getWriter().write("{\"success\": false, \"message\": \"订单保存失败\"}");
        }
    }

    private void viewCart(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");

            // 检查页面是否要离开（保存标记）
            String save = request.getParameter("save");
            if ("true".equals(save)) {
                // 保存临时购物车到数据库
                saveCartToDatabase(session, user);
            }
        }

        loadCartData(request, response, session);
    }

    /**
     * 加载购物车数据到页面
     */
    private void loadCartData(HttpServletRequest request, HttpServletResponse response, HttpSession session) throws ServletException, IOException {
        Map<Product, Integer> cartItems = new LinkedHashMap<>();
        double total = 0;

        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");

            @SuppressWarnings("unchecked")
            Map<Integer, Integer> tempCart = (Map<Integer, Integer>) session.getAttribute("tempCart");

            // 关键修复：只有在 Session 真的没有 tempCart 时（即首次访问）才查数据库
            // 不要因为 isEmpty() 就查数据库，否则清空购物车后刷新会把数据库旧数据带回来
            if (tempCart == null) {
                tempCart = cartDAO.getCart(user.getId());
                if (tempCart == null) {
                    tempCart = new LinkedHashMap<>();
                }
                session.setAttribute("tempCart", tempCart);
            }

            // 永远以 Session 中的数据为准构建显示内容
            if (!tempCart.isEmpty()) {
                for (Map.Entry<Integer, Integer> entry : tempCart.entrySet()) {
                    Product product = productDAO.getProductById(entry.getKey());
                    if (product != null) {
                        cartItems.put(product, entry.getValue());
                        total += product.getPrice() * entry.getValue();
                    }
                }
            }
        }

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("total", total);
        request.getRequestDispatcher("/shopping/user_cart.jsp").forward(request, response);
    }

    /**
     * 保存临时购物车到数据库
     * 使用 synchronized 确保同一时间只有一个线程在为该 Servlet 实例执行保存操作，防止并发冲突
     */
    private synchronized void saveCartToDatabase(HttpSession session, User user) {
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> tempCart = (Map<Integer, Integer>) session.getAttribute("tempCart");

        if (tempCart != null) {
            // 先清空数据库中的购物车
            cartDAO.clearCart(user.getId());

            // 如果临时购物车不为空，则添加新的项目到数据库
            if (!tempCart.isEmpty()) {
                for (Map.Entry<Integer, Integer> entry : tempCart.entrySet()) {
                    CartItem cartItem = new CartItem(user.getId(), entry.getKey(), entry.getValue());
                    cartDAO.addCartItem(cartItem);
                }
            }
        }
    }
}
