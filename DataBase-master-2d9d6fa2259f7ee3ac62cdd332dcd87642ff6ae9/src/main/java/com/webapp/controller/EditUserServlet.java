package com.webapp.controller;

import com.webapp.dao.UserDAO;
import com.webapp.entity.User;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/editUser")
public class EditUserServlet extends HttpServlet {
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        if (!"管理员".equals(currentUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        String userIdStr = request.getParameter("userId");
        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        try {
            Integer userId = Integer.parseInt(userIdStr);
            User user = userDAO.findById(userId);
            if (user != null) {
                request.setAttribute("user", user);
                request.getRequestDispatcher("/user/edit-user.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/profile");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/profile");
        }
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
        if (!"管理员".equals(currentUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        String userIdStr = request.getParameter("userId");
        String username = request.getParameter("username");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String role = request.getParameter("role");

        if (userIdStr == null || userIdStr.trim().isEmpty() || username == null || username.trim().isEmpty()) {
            request.setAttribute("error", "必填字段不能为空");
            doGet(request, response);
            return;
        }

        try {
            Integer userId = Integer.parseInt(userIdStr);
            User user = userDAO.findById(userId);
            if (user == null) {
                request.setAttribute("error", "用户不存在");
                response.sendRedirect(request.getContextPath() + "/profile");
                return;
            }

            if (!username.equals(user.getUsername())) {
                User existingUser = userDAO.findByUsername(username);
                if (existingUser != null) {
                    request.setAttribute("error", "用户名已被使用");
                    request.setAttribute("user", user);
                    request.getRequestDispatcher("/user/edit-user.jsp").forward(request, response);
                    return;
                }
            }

            User updatedUser = new User();
            updatedUser.setId(userId);
            updatedUser.setUsername(username);
            updatedUser.setPhone(phone);
            updatedUser.setAddress(address);
            updatedUser.setRole(role);

            boolean updateResult;
            if (!username.equals(user.getUsername())) {
                // 如果用户名发生了变化，使用带销售表更新的方法
                updateResult = userDAO.updateUserWithSales(userId, username, user.getUsername());
            } else {
                // 如果用户名没有变化，只需更新其他用户信息
                updateResult = userDAO.updateUserInfo(updatedUser);
            }

            if (updateResult) {
                request.setAttribute("success", "用户信息更新成功");
                User refreshedUser = userDAO.findById(userId);
                request.setAttribute("user", refreshedUser);
                request.getRequestDispatcher("/user/edit-user.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "用户信息更新失败");
                request.setAttribute("user", user);
                request.getRequestDispatcher("/user/edit-user.jsp").forward(request, response);
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/profile");
        }
    }
}