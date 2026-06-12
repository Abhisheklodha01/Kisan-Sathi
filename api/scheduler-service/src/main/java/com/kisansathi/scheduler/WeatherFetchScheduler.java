package com.kisansathi.scheduler;

import com.kisansathi.service.WeatherFetchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WeatherFetchScheduler {

    private final WeatherFetchService weatherFetchService;

    public WeatherFetchScheduler(WeatherFetchService weatherFetchService) {
        this.weatherFetchService = weatherFetchService;
    }

    @Scheduled(cron = "${weather.cron:0 0 0 * * *}", zone = "${weather.timezone:Asia/Kolkata}")
    public void fetchDailyWeatherReports() {
        log.info("Daily weather fetch job triggered");
        weatherFetchService.fetchAndStoreAll();
    }
}
