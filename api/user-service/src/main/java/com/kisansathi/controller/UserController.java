package com.kisansathi.controller;

import com.kisansathi.mapper.UserMapper;
import com.kisansathi.entity.User;
import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.UserService;
import com.kisansathi.wrapper.request.ForgotPasswordRequest;
import com.kisansathi.wrapper.request.LoginRequest;
import com.kisansathi.wrapper.request.RegisterUserRequest;
import com.kisansathi.wrapper.request.UpdateUserRequest;
import com.kisansathi.wrapper.response.UserResponse;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/get-all-users")
    public ResponseModel<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers().stream()
                .map(UserResponse::from)
                .toList();
        return ResponseModel.success("Users fetched successfully", users);
    }

    @GetMapping("/get-user/{id}")
    public ResponseModel<UserResponse> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseModel.success("User fetched successfully", UserResponse.from(user));
    }

    @PostMapping("/login")
    public ResponseModel<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.login(request.getEmail(), request.getPassword());
        return ResponseModel.success("Login successful", UserResponse.from(user));
    }

    @PostMapping("/register")
    public ResponseModel<UserResponse> createUser(@Valid @RequestBody RegisterUserRequest request) {
        User user = userService.createUser(UserMapper.toEntity(request));
        return ResponseModel.created("User registered successfully", UserResponse.from(user));
    }

    @PutMapping("/update-user/{id}")
    public ResponseModel<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        User user = userService.getUserById(id);
        UserMapper.applyUpdate(user, request);
        User updated = userService.updateUser(user);
        return ResponseModel.success("User updated successfully", UserResponse.from(updated));
    }

    @DeleteMapping("/delete-user/{id}")
    public ResponseModel<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseModel.deleted("User deleted successfully");
    }

    @PostMapping("/forgot-password")
    public ResponseModel<UserResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        User user = userService.forgotPassword(request.getEmail(), request.getNewPassword());
        return ResponseModel.success("Password updated successfully", UserResponse.from(user));
    }
}
