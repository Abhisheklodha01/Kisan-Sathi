package com.kisansathi.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "weather")
public class WeatherProperties {

    private String openMeteoBaseUrl = "https://api.open-meteo.com/v1/forecast";
    private String timezone = "Asia/Kolkata";
    private int forecastDays = 7;
    private int parallelism = 1;
    private long requestDelayMs = 500;
    private long rateLimitBackoffMs = 2000;
    private int maxRetries = 3;
}
