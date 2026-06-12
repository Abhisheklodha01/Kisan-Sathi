package com.kisansathi.security;

import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class AdminRoleVerifier {

    public static final String HEADER_USER_ROLE = "X-User-Role";

    public void requireAdmin(HttpServletRequest request) {
        String role = request.getHeader(HEADER_USER_ROLE);
        if (role == null || !"ADMIN".equalsIgnoreCase(role.trim())) {
            throw new ApiException(ApiErrorCode.UNAUTHORIZED, "Admin access required");
        }
    }
}
