package com.webapp.controller;

import com.webapp.dao.UserDAO;
import com.webapp.entity.User;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/user/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String phone = request.getParameter("phone");

        // 验证输入
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty() ||
                phone == null || phone.trim().isEmpty()) {
            request.setAttribute("error", "用户名、密码和电话号码不能为空");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        // 验证密码确认
        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "两次输入的密码不一致");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        // 检查用户是否已存在
        User existingUser = userDAO.findByUsername(username);
        if (existingUser != null) {
            request.setAttribute("error", "用户名已存在");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        // 创建用户对象
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setPhone(phone); // 设置电话号码

        // 注册用户
        boolean isRegistered = userDAO.RegisterAddUser(user);
        if (isRegistered) {
            // 注册成功，重定向到登录页面
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
        } else {
            // 注册失败
            request.setAttribute("error", "注册失败，请重试");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
        }
    }
}