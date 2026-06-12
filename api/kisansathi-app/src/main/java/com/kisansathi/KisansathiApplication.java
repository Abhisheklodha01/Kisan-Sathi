package com.kisansathi;

import com.kisansathi.config.AgentsProperties;
import com.kisansathi.config.AppCorsProperties;
import com.kisansathi.config.AppSecurityProperties;
import com.kisansathi.config.DataGovProperties;
import com.kisansathi.config.GeocodingProperties;
import com.kisansathi.config.JwtProperties;
import com.kisansathi.config.WeatherProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableScheduling
@EnableAsync
@EnableJpaRepositories(basePackages = "com.kisansathi.repository")
@EntityScan(basePackages = "com.kisansathi.entity")
@EnableConfigurationProperties({
    JwtProperties.class,
    AppSecurityProperties.class,
    AppCorsProperties.class,
    AgentsProperties.class,
    WeatherProperties.class,
    GeocodingProperties.class,
    DataGovProperties.class
})
public class KisansathiApplication {

    public static void main(String[] args) {
        SpringApplication.run(KisansathiApplication.class, args);
    }
}
