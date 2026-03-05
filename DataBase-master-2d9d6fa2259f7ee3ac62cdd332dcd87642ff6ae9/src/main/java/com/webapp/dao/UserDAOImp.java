package com.webapp.dao;

import com.webapp.entity.User;
import java.util.List;

public interface UserDAOImp {
    boolean insertUser(User user);
    boolean RegisterAddUser(User user);
    User findByUsername(String username);
    User findById(Integer id);
    boolean updateUser(Integer userId, User updatedUser);
    boolean updatePassword(Integer userId, String newPassword);
    List<User> findAllUsers();
    boolean deleteUser(Integer userId);
    boolean updateUserInfo(User user);
    boolean updateUserWithSales(Integer userId, String newUsername, String oldUsername);
}