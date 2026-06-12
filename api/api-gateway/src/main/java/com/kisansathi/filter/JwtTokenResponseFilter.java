package com.kisansathi.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.kisansathi.security.JwtService;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
public class JwtTokenResponseFilter implements GlobalFilter, Ordered {

    private static final Set<String> TOKEN_PATHS = Set.of(
            "/kisansathi/api/v1/users/login",
            "/kisansathi/api/v1/users/register"
    );

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public JwtTokenResponseFilter(JwtService jwtService, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (!TOKEN_PATHS.contains(path)) {
            return chain.filter(exchange);
        }

        ServerHttpResponse originalResponse = exchange.getResponse();
        DataBufferFactory bufferFactory = originalResponse.bufferFactory();

        ServerHttpResponseDecorator decoratedResponse = new ServerHttpResponseDecorator(originalResponse) {
            @Override
            public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
                return DataBufferUtils.join(body)
                        .flatMap(dataBuffer -> {
                            byte[] content = new byte[dataBuffer.readableByteCount()];
                            dataBuffer.read(content);
                            DataBufferUtils.release(dataBuffer);

                            byte[] updated = injectAccessToken(content);
                            getHeaders().setContentLength(updated.length);
                            return super.writeWith(Mono.just(bufferFactory.wrap(updated)));
                        });
            }
        };

        return chain.filter(exchange.mutate().response(decoratedResponse).build());
    }

    private byte[] injectAccessToken(byte[] content) {
        try {
            String body = new String(content, StandardCharsets.UTF_8);
            JsonNode root = objectMapper.readTree(body);

            if (!root.isObject() || !root.has("code") || !root.has("data")) {
                return content;
            }

            int code = root.get("code").asInt();
            if (code != 200 && code != 201) {
                return content;
            }

            JsonNode data = root.get("data");
            if (data == null || data.isNull() || !data.has("id")) {
                return content;
            }

            Long userId = data.get("id").asLong();
            String email = data.has("email") ? data.get("email").asText() : "";
            String role = data.has("role") ? data.get("role").asText() : "";

            String token = jwtService.generateToken(userId, email, role);
            ((ObjectNode) root).put("access_token", token);

            return objectMapper.writeValueAsBytes(root);
        } catch (Exception ex) {
            return content;
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
