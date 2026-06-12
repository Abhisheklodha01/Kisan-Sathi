package com.kisansathi;

import com.kisansathi.config.DataGovProperties;
import com.kisansathi.config.GeocodingProperties;
import com.kisansathi.config.WeatherProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableScheduling
@EnableConfigurationProperties({GeocodingProperties.class, WeatherProperties.class, DataGovProperties.class})
public class SchedularServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchedularServiceApplication.class, args);
    }
}
