package com.kisansathi.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "agents")
public class AgentsProperties {

    private String serviceUrl = "http://localhost:3000";
}
