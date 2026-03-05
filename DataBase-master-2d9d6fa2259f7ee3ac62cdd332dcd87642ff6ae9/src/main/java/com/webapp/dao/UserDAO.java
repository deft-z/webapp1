package com.webapp.dao;

import com.mysql.cj.xdevapi.SessionFactory;
import com.webapp.entity.User;
import com.webapp.util.DataSourceUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO implements UserDAOImp {
    private static final String INSERT_USER_SQL = "INSERT INTO user (username, password, phone) VALUES (?, ?, ?)";
    private static final String FIND_BY_USERNAME_SQL = "SELECT * FROM user WHERE username = ?";
    private static final String FIND_BY_ID_SQL = "SELECT * FROM user WHERE user_id = ?";
    private static final String UPDATE_USER_SQL = "UPDATE user SET phone = ?, address = ?, realname = ? WHERE user_id = ?";
    private static final String UPDATE_USERNAME_SQL = "UPDATE user SET username = ? WHERE user_id = ?";
    private static final String UPDATE_PASSWORD_SQL = "UPDATE user SET password = ? WHERE user_id = ?";
    private static final String FIND_ALL_USERS_SQL = "SELECT * FROM user";
    private static final String DELETE_USER_SQL = "DELETE FROM user WHERE user_id = ?";
    private static final String UPDATE_USER_INFO_SQL = "UPDATE user SET phone = ?, address = ?, realname = ?, role = ? WHERE user_id = ?";
    private static final String UPDATE_SALES_USERNAME_SQL = "UPDATE salestable SET username = ? WHERE username = ?";
    
    public boolean insertUser(User user) {
        if (user == null || user.getUsername() == null || user.getPassword() == null) {
            return false;
        }
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_USER_SQL)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getPhone());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean RegisterAddUser(User user) {
        return insertUser(user);
    }

    public User findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_USERNAME_SQL)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User findById(Integer userId) {
        if (userId == null) {
            return null;
        }
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateUser(Integer userId, User updatedUser) {
        if (userId == null || updatedUser == null) {
            return false;
        }
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_USER_SQL)) {
            ps.setString(1, updatedUser.getPhone());
            ps.setString(2, updatedUser.getAddress());
            ps.setString(3, updatedUser.getRealname());
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePassword(Integer userId, String newPassword) {
        if (userId == null || newPassword == null || newPassword.trim().isEmpty()) {
            return false;
        }
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PASSWORD_SQL)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<User> findAllUsers() {
        List<User> users = new ArrayList<>();
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL_USERS_SQL)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    try {
                        users.add(mapRowToUser(rs));
                    } catch (SQLException e) {
                        System.err.println("Error mapping user row: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
            System.out.println("Total users found: " + users.size());
        } catch (SQLException e) {
            System.err.println("Error in findAllUsers: " + e.getMessage());
            e.printStackTrace();
        }
        return users;
    }

    public boolean deleteUser(Integer userId) {
        if (userId == null) {
            return false;
        }
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_USER_SQL)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateUserInfo(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        try (Connection conn = DataSourceUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_USER_INFO_SQL)) {
            ps.setString(1, user.getPhone());
            ps.setString(2, user.getAddress());
            ps.setString(3, user.getRealname());
            ps.setString(4, user.getRole());
            ps.setInt(5, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateUserWithSales(Integer userId, String newUsername, String oldUsername) {
        if (userId == null || newUsername == null || newUsername.trim().isEmpty() || oldUsername == null) {
            return false;
        }
        
        Connection conn = null;
        try {
            conn = DataSourceUtil.getConnection();
            conn.setAutoCommit(false); // 开始事务
            
            // 先临时禁用外键检查
            try (PreparedStatement psDisableFK = conn.prepareStatement("SET FOREIGN_KEY_CHECKS = 0")) {
                psDisableFK.executeUpdate();
            }
            
            // 更新销售表中的用户名
            try (PreparedStatement psSales = conn.prepareStatement(UPDATE_SALES_USERNAME_SQL)) {
                psSales.setString(1, newUsername);
                psSales.setString(2, oldUsername);
                psSales.executeUpdate();
            }
            
            // 更新用户表中的用户名
            try (PreparedStatement psUser = conn.prepareStatement(UPDATE_USERNAME_SQL)) {
                psUser.setString(1, newUsername);
                psUser.setInt(2, userId);
                int rowsAffected = psUser.executeUpdate();
                System.out.println("User table update affected " + rowsAffected + " rows");
            }
            
            // 重新启用外键检查
            try (PreparedStatement psEnableFK = conn.prepareStatement("SET FOREIGN_KEY_CHECKS = 1")) {
                psEnableFK.executeUpdate();
            }
            
            conn.commit(); // 提交事务
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (conn != null) conn.rollback(); // 回滚事务
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // 恢复自动提交
                    // 确保外键检查被重新启用
                    try (PreparedStatement psEnableFK = conn.prepareStatement("SET FOREIGN_KEY_CHECKS = 1")) {
                        psEnableFK.executeUpdate();
                    } catch (SQLException ex) {
                        // 忽略此异常，因为主要操作已完成
                    }
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setRealname(rs.getString("realname"));
        System.out.println("Mapped user: id=" + user.getId() + ", username=" + user.getUsername() + ", role=" + user.getRole()+ ", phone=" + user.getPhone());
        return user;
    }
}