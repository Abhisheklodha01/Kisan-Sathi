package com.kisansathi.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "geocoding")
public class GeocodingProperties {

    private String nominatimBaseUrl = "https://nominatim.openstreetmap.org/search";
    private String userAgent = "KisanMind/1.0";
    private int batchSize = 100;
    private int parallelism = 6;
    private long requestDelayMs = 1000;
    private long rateLimitBackoffMs = 5000;
    private int maxRetries = 3;
    private String timezone = "Asia/Kolkata";
    private String cron = "0 0 6 * * *";
}
