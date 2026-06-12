package com.kisansathi.service;

import com.kisansathi.client.OpenMeteoClient;
import com.kisansathi.client.OpenMeteoClient.DailyWeather;
import com.kisansathi.client.OpenMeteoClient.OpenMeteoForecast;
import com.kisansathi.config.WeatherProperties;
import com.kisansathi.entity.VillageMaster;
import com.kisansathi.entity.WeatherReport;
import com.kisansathi.repository.VillageRepository;
import com.kisansathi.weather.WeatherCodeDescription;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WeatherFetchService {

    private final VillageRepository villageRepository;
    private final WeatherReportStoreService weatherReportStoreService;
    private final OpenMeteoClient openMeteoClient;
    private final WeatherProperties properties;
    private final Executor weatherExecutor;
    private final SyncJobManager syncJobManager;

    public static final String JOB_ID = "weather";

    public WeatherFetchService(
            VillageRepository villageRepository,
            WeatherReportStoreService weatherReportStoreService,
            OpenMeteoClient openMeteoClient,
            WeatherProperties properties,
            @Qualifier("weatherExecutor") Executor weatherExecutor,
            SyncJobManager syncJobManager) {
        this.villageRepository = villageRepository;
        this.weatherReportStoreService = weatherReportStoreService;
        this.openMeteoClient = openMeteoClient;
        this.properties = properties;
        this.weatherExecutor = weatherExecutor;
        this.syncJobManager = syncJobManager;
    }

    @Async("backgroundSyncExecutor")
    public void fetchAndStoreAllAsync() {
        fetchAndStoreAll();
    }

    public void fetchAndStoreAll() {
        syncJobManager.markStarted(JOB_ID);
        try {
            fetchAndStoreAllInternal();
        } finally {
            syncJobManager.markFinished(JOB_ID);
        }
    }

    private void fetchAndStoreAllInternal() {
        List<VillageMaster> villages = villageRepository.findVillagesWithCoordinates();
        if (villages.isEmpty()) {
            log.info("No villages with coordinates for weather fetch");
            return;
        }

        log.info(
                "Weather fetch started, villages={}, parallelism={}",
                villages.size(),
                properties.getParallelism());

        AtomicInteger success = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();

        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (VillageMaster village : villages) {
            if (syncJobManager.isStopRequested(JOB_ID)) {
                log.info("Weather fetch stop requested, skipping remaining villages");
                break;
            }
            futures.add(CompletableFuture.runAsync(
                    () -> {
                        if (syncJobManager.isStopRequested(JOB_ID)) {
                            return;
                        }
                        if (fetchAndStoreForVillage(village)) {
                            success.incrementAndGet();
                        } else {
                            failed.incrementAndGet();
                        }
                    },
                    weatherExecutor));
        }

        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        if (syncJobManager.isStopRequested(JOB_ID)) {
            log.info("Weather fetch stopped, success={}, failed={}", success.get(), failed.get());
        } else {
            log.info("Weather fetch finished, success={}, failed={}", success.get(), failed.get());
        }
    }

    public boolean fetchAndStoreForVillage(VillageMaster village) {
        try {
            Optional<OpenMeteoForecast> forecastOptional = openMeteoClient.fetchForecast(village);
            if (forecastOptional.isEmpty()) {
                return false;
            }

            OpenMeteoForecast forecast = forecastOptional.get();
            DailyWeather daily = forecast.getDaily();
            if (daily == null || daily.getTime() == null || daily.getTime().isEmpty()) {
                log.warn("Empty daily weather for village id={}", village.getId());
                return false;
            }

            LocalDateTime fetchedAt = LocalDateTime.now();
            LocalDate today = LocalDate.now(ZoneId.of(properties.getTimezone()));

            List<WeatherReport> reports = new ArrayList<>();
            for (int i = 0; i < daily.getTime().size(); i++) {
                LocalDate reportDate = LocalDate.parse(daily.getTime().get(i));
                Integer weatherCode = getDailyInteger(daily.getWeatherCode(), i);
                if (weatherCode == null) {
                    continue;
                }

                WeatherReport report = new WeatherReport();
                report.setVillageId(village.getId());
                report.setReportDate(reportDate);
                report.setWeatherCode(weatherCode);
                report.setWeatherDescription(WeatherCodeDescription.describe(weatherCode));
                report.setTemperatureMax(getDailyDecimal(daily.getTemperature2mMax(), i));
                report.setTemperatureMin(getDailyDecimal(daily.getTemperature2mMin(), i));
                report.setPrecipitationSum(getDailyDecimal(daily.getPrecipitationSum(), i));
                report.setPrecipitationProbabilityMax(getDailyInteger(daily.getPrecipitationProbabilityMax(), i));
                report.setFetchedAt(fetchedAt);

                if (reportDate.equals(today) && forecast.getCurrent() != null) {
                    report.setCurrentTemperature(forecast.getCurrent().getTemperature2m());
                    report.setCurrentHumidity(forecast.getCurrent().getRelativeHumidity2m());
                    report.setCurrentWindSpeed(forecast.getCurrent().getWindSpeed10m());
                    report.setCurrentPrecipitation(forecast.getCurrent().getPrecipitation());
                }

                reports.add(report);
            }

            if (reports.isEmpty()) {
                log.warn("No weather rows built for village id={}", village.getId());
                return false;
            }

            weatherReportStoreService.replaceVillageReports(village.getId(), reports);
            log.debug("Stored {} weather reports for village id={}", reports.size(), village.getId());
            return true;
        } catch (Exception ex) {
            log.error("Weather fetch failed for village id={}", village.getId(), ex);
            return false;
        }
    }

    private Integer getDailyInteger(List<Integer> values, int index) {
        if (values == null || index >= values.size()) {
            return null;
        }
        return values.get(index);
    }

    private BigDecimal getDailyDecimal(List<BigDecimal> values, int index) {
        if (values == null || index >= values.size()) {
            return null;
        }
        return values.get(index);
    }
}
