package com.kisansathi.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kisansathi.config.AppSecurityProperties;
import com.kisansathi.model.ResponseModel;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_EMAIL = "X-User-Email";
    public static final String HEADER_USER_ROLE = "X-User-Role";

    private final JwtService jwtService;
    private final AppSecurityProperties appSecurityProperties;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            AppSecurityProperties appSecurityProperties,
            ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.appSecurityProperties = appSecurityProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return HttpMethod.OPTIONS.matches(request.getMethod());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String path = request.getServletPath();

        if (isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = extractBearerToken(request);
        if (token == null || !jwtService.isValid(token)) {
            writeUnauthorized(response, "Missing or invalid access token");
            return;
        }

        Claims claims = jwtService.parseToken(token);
        request.setAttribute(HEADER_USER_ID, String.valueOf(jwtService.getUserId(claims)));
        request.setAttribute(HEADER_USER_EMAIL, claims.get(JwtService.CLAIM_EMAIL, String.class));
        request.setAttribute(HEADER_USER_ROLE, claims.get(JwtService.CLAIM_ROLE, String.class));

        filterChain.doFilter(new AuthenticatedRequestWrapper(request), response);
    }

    private boolean isPublicPath(String path) {
        return appSecurityProperties.getPublicPaths().stream()
                .anyMatch(publicPath -> path.equals(publicPath) || path.startsWith(publicPath + "/"));
    }

    private String extractBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        String token = authorization.substring(7).trim();
        return token.isEmpty() ? null : token;
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), ResponseModel.error(401, message));
    }
}
