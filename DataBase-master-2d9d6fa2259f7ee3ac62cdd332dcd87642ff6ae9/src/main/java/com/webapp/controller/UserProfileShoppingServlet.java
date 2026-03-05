package com.webapp.controller;

import com.webapp.dao.UserDAO;
import com.webapp.entity.User;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * UserProfileShoppingServlet - 用户购物系统的个人信息修改Servlet
 * 处理购物系统中的个人信息修改逻辑
 * 与商品管理系统的个人中心独立隔离
 */
@WebServlet("/shoppingProfile")
public class UserProfileShoppingServlet extends HttpServlet {
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        User refreshedUser = userDAO.findById(currentUser.getId());
        if (refreshedUser != null) {
            session.setAttribute("user", refreshedUser);
            request.setAttribute("user", refreshedUser);
        }

        request.getRequestDispatcher("/user/user_profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String action = request.getParameter("action");

        if ("updateInfo".equals(action)) {
            updateUserInfo(request, response, currentUser);
        } else if ("updatePassword".equals(action)) {
            updatePassword(request, response, currentUser);
        } else {
            response.sendRedirect(request.getContextPath() + "/shoppingProfile");
        }
    }

    /**
     * 更新用户个人信息（购物系统）
     * 支持修改：用户名、电话、真实姓名、地址
     */
    private void updateUserInfo(HttpServletRequest request, HttpServletResponse response, User currentUser) throws ServletException, IOException {
        String username = request.getParameter("username");
        String phone = request.getParameter("phone");
        String realname = request.getParameter("realname");
        String address = request.getParameter("address");
        System.out.println("username: " + username+" phone: " + phone+" realname: " + realname+" address: " + address);

        // 验证必填字段
        if (username == null || username.trim().isEmpty()) {
            request.setAttribute("error", "用户名不能为空");
            loadUserProfile(request, currentUser);
            request.getRequestDispatcher("/user/user_profile.jsp").forward(request, response);
            return;
        }

        // 检查用户名是否已被使用
        if (!username.equals(currentUser.getUsername())) {
            User existingUser = userDAO.findByUsername(username);
            if (existingUser != null) {
                request.setAttribute("error", "用户名已被使用");
                loadUserProfile(request, currentUser);
                request.getRequestDispatcher("/user/user_profile.jsp").forward(request, response);
                return;
            }
        }

        try {
            boolean updateResult;
            if (!username.equals(currentUser.getUsername())) {
                // 如果用户名发生了变化，使用带销售表更新的方法
                updateResult = userDAO.updateUserWithSales(currentUser.getId(), username, currentUser.getUsername());
            } else {
                // 如果用户名没有变化，只需更新其他用户信息
                User updatedUser = new User();
                updatedUser.setId(currentUser.getId());
                updatedUser.setUsername(username);
                updatedUser.setPhone(phone != null ? phone.trim() : null);
                updatedUser.setAddress(address != null ? address.trim() : null);
                updatedUser.setRealname(realname != null ? realname.trim() : null);
                updatedUser.setRole(currentUser.getRole());
                
                updateResult = userDAO.updateUserInfo(updatedUser);
            }
            
            if (updateResult) {
                // 重新加载用户信息以反映最新的更改
                User refreshedUser = userDAO.findById(currentUser.getId());
                if (refreshedUser != null) {
                    request.getSession().setAttribute("user", refreshedUser);
                    request.setAttribute("user", refreshedUser);
                }
                request.setAttribute("success", "个人信息更新成功");
            } else {
                request.setAttribute("error", "个人信息更新失败");
            }

        } catch (Exception e) {
            System.err.println("Error updating user profile: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "更新过程中出现错误，请稍后重试");
        }

        loadUserProfile(request, currentUser);
        request.getRequestDispatcher("/user/user_profile.jsp").forward(request, response);
    }

    /**
     * 更新用户密码（购物系统）
     */
    private void updatePassword(HttpServletRequest request, HttpServletResponse response, User currentUser) throws ServletException, IOException {
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        // 验证所有密码字段
        if (oldPassword == null || oldPassword.trim().isEmpty() ||
                newPassword == null || newPassword.trim().isEmpty() ||
                confirmPassword == null || confirmPassword.trim().isEmpty()) {
            request.setAttribute("passwordError", "所有密码字段不能为空");
            loadUserProfile(request, currentUser);
            request.getRequestDispatcher("/user/user_profile.jsp").forward(request, response);
            return;
        }

        // 验证旧密码
        if (!currentUser.getPassword().equals(oldPassword)) {
            request.setAttribute("passwordError", "旧密码不正确");
            loadUserProfile(request, currentUser);
            request.getRequestDispatcher("/user/user_profile.jsp").forward(request, response);
            return;
        }

        // 验证新密码长度
        if (newPassword.length() < 6) {
            request.setAttribute("passwordError", "新密码长度不能少于6位");
            loadUserProfile(request, currentUser);
            request.getRequestDispatcher("/user/user_profile.jsp").forward(request, response);
            return;
        }

        // 验证两次输入的新密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("passwordError", "两次输入的新密码不一致");
            loadUserProfile(request, currentUser);
            request.getRequestDispatcher("/user/user_profile.jsp").forward(request, response);
            return;
        }

        try {
            // 更新密码
            if (userDAO.updatePassword(currentUser.getId(), newPassword)) {
                currentUser.setPassword(newPassword);
                request.getSession().setAttribute("user", currentUser);
                request.setAttribute("passwordSuccess", "密码修改成功");
            } else {
                request.setAttribute("passwordError", "密码修改失败");
            }
        } catch (Exception e) {
            System.err.println("Error updating password: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("passwordError", "修改密码过程中出现错误，请稍后重试");
        }

        loadUserProfile(request, currentUser);
        request.getRequestDispatcher("/user/user_profile.jsp").forward(request, response);
    }

    /**
     * 加载用户信息到请求属性
     */
    private void loadUserProfile(HttpServletRequest request, User currentUser) {
        User refreshedUser = userDAO.findById(currentUser.getId());
        if (refreshedUser != null) {
            request.setAttribute("user", refreshedUser);
        }
    }
}
