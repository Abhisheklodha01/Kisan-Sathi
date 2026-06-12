package com.kisansathi.service;

import com.kisansathi.entity.User;
import java.util.List;

public interface UserService {
    User createUser(User user);

    User registerUser(User user);

    User createAdminUser(User user);

    User getUserById(Long id);

    User updateUser(User user);

    void deleteUser(Long id);

    User forgotPassword(String email, String newPassword);

    User login(String email, String password);

    List<User> getAllUsers();
}
