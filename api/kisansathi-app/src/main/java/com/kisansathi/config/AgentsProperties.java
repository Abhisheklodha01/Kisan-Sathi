package com.kisansathi.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "agents")
public class AgentsProperties {

    private String serviceUrl = "https://kisan-sathi-ai.onrender.com";
    private long connectTimeoutMs = 10_000;
    private long readTimeoutMs = 120_000;
}
