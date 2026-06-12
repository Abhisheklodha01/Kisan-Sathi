package com.kisansathi.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

public class AuthenticatedRequestWrapper extends HttpServletRequestWrapper {

    private final Map<String, String> headers = new HashMap<>();

    public AuthenticatedRequestWrapper(HttpServletRequest request) {
        super(request);
        copyAttribute(request, JwtAuthenticationFilter.HEADER_USER_ID);
        copyAttribute(request, JwtAuthenticationFilter.HEADER_USER_EMAIL);
        copyAttribute(request, JwtAuthenticationFilter.HEADER_USER_ROLE);
    }

    private void copyAttribute(HttpServletRequest request, String headerName) {
        Object value = request.getAttribute(headerName);
        if (value != null) {
            headers.put(headerName, value.toString());
        }
    }

    @Override
    public String getHeader(String name) {
        if (headers.containsKey(name)) {
            return headers.get(name);
        }
        return super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        return Collections.enumeration(headers.keySet());
    }
}
