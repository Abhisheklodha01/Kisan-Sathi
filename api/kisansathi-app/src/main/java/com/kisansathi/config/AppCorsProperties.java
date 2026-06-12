package com.kisansathi.config;

import java.util.Arrays;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.cors")
public class AppCorsProperties {

    private String allowedOrigins = "http://localhost:5173,https://mykisansathi.netlify.app";

    private String allowedOriginPatterns = "http://localhost:*";

    public List<String> getAllowedOriginList() {
        return splitCsv(allowedOrigins);
    }

    public List<String> getAllowedOriginPatternList() {
        return splitCsv(allowedOriginPatterns);
    }

    private List<String> splitCsv(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(entry -> !entry.isEmpty())
                .toList();
    }
}
