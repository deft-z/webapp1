package com.webapp.controller;

import com.webapp.dao.UserDAO;
import com.webapp.entity.User;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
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

        User user = (User) session.getAttribute("user");
        User currentUser = userDAO.findById(user.getId());
        if (currentUser != null) {
            session.setAttribute("user", currentUser);
            request.setAttribute("user", currentUser);
        }

        loadUserListIfAdmin(request, currentUser);
        request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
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
        } else if ("deleteUser".equals(action)) {
            deleteUser(request, response, currentUser);
        } else {
            response.sendRedirect(request.getContextPath() + "/profile");
        }
    }

    private void updateUserInfo(HttpServletRequest request, HttpServletResponse response, User currentUser) throws ServletException, IOException {
        String username = request.getParameter("username");

        if (username == null || username.trim().isEmpty()) {
            request.setAttribute("error", "用户名不能为空");
            loadUserListIfAdmin(request, currentUser);
            request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
            return;
        }

        if (!username.equals(currentUser.getUsername())) {
            User existingUser = userDAO.findByUsername(username);
            if (existingUser != null) {
                request.setAttribute("error", "用户名已被使用");
                loadUserListIfAdmin(request, currentUser);
                request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
                return;
            }
        }

        boolean updateResult;
        if (!username.equals(currentUser.getUsername())) {
            // 如果用户名发生了变化，使用带销售表更新的方法
            updateResult = userDAO.updateUserWithSales(currentUser.getId(), username, currentUser.getUsername());
        } else {
            // 如果用户名没有变化，只需更新用户信息
            User updatedUser = new User();
            updatedUser.setId(currentUser.getId());
            updatedUser.setUsername(username);
            updateResult = userDAO.updateUser(currentUser.getId(), updatedUser);
        }

        if (updateResult) {
            User refreshedUser = userDAO.findById(currentUser.getId());
            request.getSession().setAttribute("user", refreshedUser);
            request.setAttribute("success", "个人信息更新成功");
            request.setAttribute("user", refreshedUser);
        } else {
            request.setAttribute("error", "个人信息更新失败");
        }

        loadUserListIfAdmin(request, currentUser);
        request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
    }

    private void updatePassword(HttpServletRequest request, HttpServletResponse response, User currentUser) throws ServletException, IOException {
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (oldPassword == null || oldPassword.trim().isEmpty() ||
                newPassword == null || newPassword.trim().isEmpty() ||
                confirmPassword == null || confirmPassword.trim().isEmpty()) {
            request.setAttribute("passwordError", "所有密码字段不能为空");
            request.setAttribute("showPasswordSection", true); // 添加标志显示密码修改部分
            loadUserListIfAdmin(request, currentUser);
            request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
            return;
        }

        if (!currentUser.getPassword().equals(oldPassword)) {
            request.setAttribute("passwordError", "旧密码不正确");
            request.setAttribute("showPasswordSection", true); // 添加标志显示密码修改部分
            loadUserListIfAdmin(request, currentUser);
            request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
            return;
        }

        if (newPassword.length() < 6) {
            request.setAttribute("passwordError", "新密码长度不能少于6位");
            request.setAttribute("showPasswordSection", true); // 添加标志显示密码修改部分
            loadUserListIfAdmin(request, currentUser);
            request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("passwordError", "两次输入的新密码不一致");
            request.setAttribute("showPasswordSection", true); // 添加标志显示密码修改部分
            loadUserListIfAdmin(request, currentUser);
            request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
            return;
        }

        if (userDAO.updatePassword(currentUser.getId(), newPassword)) {
            currentUser.setPassword(newPassword);
            request.getSession().setAttribute("user", currentUser);
            request.setAttribute("passwordSuccess", "密码修改成功");
            request.setAttribute("showPasswordSection", true); // 添加标志显示密码修改部分
        } else {
            request.setAttribute("passwordError", "密码修改失败");
            request.setAttribute("showPasswordSection", true); // 添加标志显示密码修改部分
        }

        User refreshedUser = userDAO.findById(currentUser.getId());
        request.setAttribute("user", refreshedUser);
        loadUserListIfAdmin(request, currentUser);
        request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response, User currentUser) throws ServletException, IOException {
        if (!"管理员".equals(currentUser.getRole())) {
            request.setAttribute("error", "您没有权限执行此操作");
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
            if (userId.equals(currentUser.getId())) {
                request.setAttribute("error", "不能删除自己");
            } else if (userDAO.deleteUser(userId)) {
                request.setAttribute("success", "用户删除成功");
            } else {
                request.setAttribute("error", "用户删除失败");
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "无效的用户ID");
        }

        response.sendRedirect(request.getContextPath() + "/profile");
    }

    private void loadUserListIfAdmin(HttpServletRequest request, User currentUser) {
        if (currentUser == null) {
            System.err.println("Error: currentUser is null");
            return;
        }

        if ("管理员".equals(currentUser.getRole())) {
            List<User> allUsers = userDAO.findAllUsers();
            String userCount = "DEBUG: allUsers size: " + (allUsers != null ? allUsers.size() : "null");
            System.out.println(userCount);
            request.setAttribute("allUsers", allUsers);
        } else {
            String notAdminMsg = "DEBUG: User is not admin, role=" + currentUser.getRole();
            System.out.println(notAdminMsg);
        }
    }
}