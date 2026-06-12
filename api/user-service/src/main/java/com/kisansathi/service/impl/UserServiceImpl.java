package com.kisansathi.service.impl;

import com.kisansathi.entity.User;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.repository.UserRepository;
import com.kisansathi.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private static final Set<String> PUBLIC_REGISTRATION_ROLES = Set.of("USER", "FARMER");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new ApiException(ApiErrorCode.CONFLICT, ApiErrorCode.EMAIL_ALREADY_EXISTS);
        }
        if (userRepository.existsByPhoneNumber(user.getPhoneNumber())) {
            throw new ApiException(ApiErrorCode.CONFLICT, ApiErrorCode.PHONE_ALREADY_EXISTS);
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User registerUser(User user) {
        String role = user.getRole() == null ? "" : user.getRole().trim().toUpperCase();
        if (!PUBLIC_REGISTRATION_ROLES.contains(role)) {
            throw new ApiException(
                    ApiErrorCode.BAD_REQUEST,
                    "Registration role must be USER or FARMER");
        }
        user.setRole(role);
        if (user.getStatus() == null || user.getStatus().isBlank()) {
            user.setStatus("ACTIVE");
        }
        return createUser(user);
    }

    @Override
    public User createAdminUser(User user) {
        user.setRole("ADMIN");
        user.setStatus("ACTIVE");
        return createUser(user);
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.USER_NOT_FOUND));
    }

    @Override
    public User updateUser(User user) {
        userRepository.findById(user.getId())
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.USER_NOT_FOUND));

        userRepository.findByEmail(user.getEmail()).ifPresent(existing -> {
            if (!existing.getId().equals(user.getId())) {
                throw new ApiException(ApiErrorCode.CONFLICT, ApiErrorCode.EMAIL_ALREADY_EXISTS);
            }
        });
        userRepository.findByPhoneNumber(user.getPhoneNumber()).ifPresent(existing -> {
            if (!existing.getId().equals(user.getId())) {
                throw new ApiException(ApiErrorCode.CONFLICT, ApiErrorCode.PHONE_ALREADY_EXISTS);
            }
        });

        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.USER_NOT_FOUND);
        }
        userRepository.deleteById(id);
    }

    @Override
    public User forgotPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.USER_NOT_FOUND));
        user.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(
                        ApiErrorCode.UNAUTHORIZED,
                        ApiErrorCode.INVALID_EMAIL_OR_PASSWORD));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ApiException(ApiErrorCode.UNAUTHORIZED, ApiErrorCode.INVALID_PASSWORD);
        }
        return user;
    }
}
