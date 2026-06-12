package com.kisansathi.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AgentsRestTemplateConfig {

    @Bean
    @Qualifier("agentsRestTemplate")
    public RestTemplate agentsRestTemplate(
            RestTemplateBuilder builder,
            AgentsProperties agentsProperties) {
        return builder
                .setConnectTimeout(Duration.ofMillis(agentsProperties.getConnectTimeoutMs()))
                .setReadTimeout(Duration.ofMillis(agentsProperties.getReadTimeoutMs()))
                .build();
    }
}
