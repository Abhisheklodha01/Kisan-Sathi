package com.kisansathi.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppSecurityProperties {

    private List<String> publicPaths = new ArrayList<>();
}
