package com.webapp.controller;

import com.webapp.dao.UserDAO;
import com.webapp.entity.User;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/user/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // 验证输入
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "用户名和密码不能为空");
            request.getRequestDispatcher("/user/login.jsp").forward(request, response);
            return;
        }

        // 验证用户凭据
        User user = userDAO.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            // 登录成功，将用户信息存储在session中
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            // 根据用户角色重定向到不同的系统
            String userRole = user.getRole();

            if ("管理员".equalsIgnoreCase(userRole)) {
                // 管理员跳转到管理系统主页
                response.sendRedirect(request.getContextPath() + "/user/index.jsp");
            } else {
                // 普通用户跳转到购物系统
                response.sendRedirect(request.getContextPath() + "/user/user_index.jsp");
            }
        } else {
            // 登录失败
            request.setAttribute("error", "用户名或密码错误");
            request.getRequestDispatcher("/user/login.jsp").forward(request, response);
        }
    }
}