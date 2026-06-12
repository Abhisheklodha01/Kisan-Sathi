package com.kisansathi.gateway;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kisansathi.config.AgentsProperties;
import com.kisansathi.model.ResponseModel;
import com.kisansathi.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@RestController
@RequestMapping("/api/v1/agents")
public class AgentsProxyController {

    private final RestTemplate agentsRestTemplate;
    private final AgentsProperties agentsProperties;
    private final ObjectMapper objectMapper;

    public AgentsProxyController(
            @Qualifier("agentsRestTemplate") RestTemplate agentsRestTemplate,
            AgentsProperties agentsProperties,
            ObjectMapper objectMapper) {
        this.agentsRestTemplate = agentsRestTemplate;
        this.agentsProperties = agentsProperties;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/chat")
    public ResponseEntity<String> proxyChat(
            HttpServletRequest request,
            @RequestBody String body) {
        String targetUrl = trimTrailingSlash(agentsProperties.getServiceUrl()) + "/api/v1/agents/chat";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        copyHeader(request, headers, HttpHeaders.AUTHORIZATION);
        copyHeader(request, headers, JwtAuthenticationFilter.HEADER_USER_ID);
        copyHeader(request, headers, JwtAuthenticationFilter.HEADER_USER_EMAIL);
        copyHeader(request, headers, JwtAuthenticationFilter.HEADER_USER_ROLE);

        try {
            ResponseEntity<String> response = agentsRestTemplate.exchange(
                    targetUrl,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class);
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
        } catch (HttpStatusCodeException ex) {
            log.warn(
                    "Agents service returned {} for {}",
                    ex.getStatusCode().value(),
                    targetUrl);
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
        } catch (ResourceAccessException ex) {
            log.error("Agents service unreachable at {}", targetUrl, ex);
            return jsonError(
                    HttpStatus.BAD_GATEWAY,
                    502,
                    "AI agents service is unreachable. Configure AGENTS_SERVICE_URL on the API "
                            + "(current target: "
                            + agentsProperties.getServiceUrl()
                            + ").");
        } catch (Exception ex) {
            log.error("Agents proxy failed for {}", targetUrl, ex);
            return jsonError(HttpStatus.BAD_GATEWAY, 502, "Failed to proxy request to AI agents service");
        }
    }

    private ResponseEntity<String> jsonError(HttpStatus status, int code, String message) {
        try {
            String body = objectMapper.writeValueAsString(ResponseModel.error(code, message));
            return ResponseEntity.status(status)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);
        } catch (JsonProcessingException ex) {
            return ResponseEntity.status(status).body("{\"code\":" + code + ",\"message\":\"" + message + "\"}");
        }
    }

    private void copyHeader(HttpServletRequest request, HttpHeaders headers, String name) {
        String value = request.getHeader(name);
        if (value != null && !value.isBlank()) {
            headers.set(name, value);
        }
    }

    private String trimTrailingSlash(String url) {
        return url.replaceAll("/+$", "");
    }
}
