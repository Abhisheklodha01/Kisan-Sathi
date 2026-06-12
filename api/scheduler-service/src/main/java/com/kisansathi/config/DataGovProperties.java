package com.kisansathi.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "data-gov")
public class DataGovProperties {

    private String baseUrl = "https://api.data.gov.in/resource/9ef84268-d588-465a-a308-a864a43d0070";
    private String apiKey;
    private int pageLimit = 1000;
    private int batchSize = 500;
    private String timezone = "Asia/Kolkata";
    private String syncCron = "0 0 2 * * *";
    private long requestDelayMs = 100;
    private int webClientMaxInMemoryMb = 16;
}
