package com.kisansathi.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.kisansathi.model.ResponseModel;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@ControllerAdvice
public class JwtTokenResponseAdvice implements ResponseBodyAdvice<Object> {

    private static final String LOGIN_PATH = "/api/v1/users/login";
    private static final String REGISTER_PATH = "/api/v1/users/register";

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public JwtTokenResponseAdvice(JwtService jwtService, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(
            MethodParameter returnType,
            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request,
            ServerHttpResponse response) {
        String path = request.getURI().getPath();
        if (!path.endsWith(LOGIN_PATH) && !path.endsWith(REGISTER_PATH)) {
            return body;
        }

        if (!(body instanceof ResponseModel<?> responseModel) || responseModel.getData() == null) {
            return body;
        }

        int code = responseModel.getCode();
        if (code != 200 && code != 201) {
            return body;
        }

        JsonNode root = objectMapper.valueToTree(body);
        if (!root.isObject() || !root.has("data")) {
            return body;
        }

        JsonNode data = root.get("data");
        if (!data.has("id")) {
            return body;
        }

        Long userId = data.get("id").asLong();
        String email = data.has("email") ? data.get("email").asText() : "";
        String role = data.has("role") ? data.get("role").asText() : "";
        String token = jwtService.generateToken(userId, email, role);
        ((ObjectNode) root).put("access_token", token);
        return root;
    }
}
