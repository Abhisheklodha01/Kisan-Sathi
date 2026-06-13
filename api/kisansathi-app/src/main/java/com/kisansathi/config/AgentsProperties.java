package com.kisansathi.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "agents")
public class AgentsProperties {

    private static final long FIVE_MINUTES_MS = 300_000;

    private String serviceUrl = "https://kisan-sathi-ai.onrender.com";
    private long connectTimeoutMs = FIVE_MINUTES_MS;
    private long readTimeoutMs = FIVE_MINUTES_MS;
    private int maxRetries = 3;
    private long retryBackoffMs = 5_000;
}
