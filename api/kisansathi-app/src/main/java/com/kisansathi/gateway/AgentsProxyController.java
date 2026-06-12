package com.kisansathi.gateway;

import com.kisansathi.config.AgentsProperties;
import com.kisansathi.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/v1/agents")
public class AgentsProxyController {

    private final RestTemplate restTemplate;
    private final AgentsProperties agentsProperties;

    public AgentsProxyController(RestTemplate restTemplate, AgentsProperties agentsProperties) {
        this.restTemplate = restTemplate;
        this.agentsProperties = agentsProperties;
    }

    @PostMapping("/chat")
    public ResponseEntity<String> proxyChat(
            HttpServletRequest request,
            @RequestBody String body) {
        String targetUrl = trimTrailingSlash(agentsProperties.getServiceUrl()) + "/api/v1/agents/chat";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        copyHeader(request, headers, JwtAuthenticationFilter.HEADER_USER_ID);
        copyHeader(request, headers, JwtAuthenticationFilter.HEADER_USER_EMAIL);
        copyHeader(request, headers, JwtAuthenticationFilter.HEADER_USER_ROLE);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    targetUrl,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class);
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
        } catch (HttpStatusCodeException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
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
