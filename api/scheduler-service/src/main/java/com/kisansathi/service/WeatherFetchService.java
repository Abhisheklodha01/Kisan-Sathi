package com.kisansathi.service;

import com.kisansathi.client.OpenMeteoClient;
import com.kisansathi.client.OpenMeteoClient.DailyWeather;
import com.kisansathi.client.OpenMeteoClient.OpenMeteoForecast;
import com.kisansathi.config.WeatherProperties;
import com.kisansathi.dto.DistrictKey;
import com.kisansathi.entity.VillageMaster;
import com.kisansathi.entity.WeatherReport;
import com.kisansathi.repository.VillageRepository;
import com.kisansathi.weather.WeatherCodeDescription;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WeatherFetchService {

    private final VillageRepository villageRepository;
    private final WeatherReportStoreService weatherReportStoreService;
    private final OpenMeteoClient openMeteoClient;
    private final WeatherProperties properties;
    private final SyncJobManager syncJobManager;

    public static final String JOB_ID = "weather";

    public WeatherFetchService(
            VillageRepository villageRepository,
            WeatherReportStoreService weatherReportStoreService,
            OpenMeteoClient openMeteoClient,
            WeatherProperties properties,
            SyncJobManager syncJobManager) {
        this.villageRepository = villageRepository;
        this.weatherReportStoreService = weatherReportStoreService;
        this.openMeteoClient = openMeteoClient;
        this.properties = properties;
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
        List<VillageMaster> villages = villageRepository.findAll();
        if (villages.isEmpty()) {
            log.info("No villages found for weather fetch");
            return;
        }

        Map<DistrictKey, List<VillageMaster>> villagesByDistrict = groupByDistrict(villages);
        log.info(
                "Weather fetch started, districts={}, villages={}",
                villagesByDistrict.size(),
                villages.size());

        int districtsFetched = 0;
        int districtsSkipped = 0;
        int villagesUpdated = 0;
        int villagesFailed = 0;

        for (Map.Entry<DistrictKey, List<VillageMaster>> entry : villagesByDistrict.entrySet()) {
            if (syncJobManager.isStopRequested(JOB_ID)) {
                log.info("Weather fetch stop requested, skipping remaining districts");
                break;
            }

            DistrictKey districtKey = entry.getKey();
            List<VillageMaster> districtVillages = entry.getValue();
            Optional<VillageMaster> representative = findRepresentative(districtVillages);
            if (representative.isEmpty()) {
                districtsSkipped++;
                log.debug(
                        "Skipping district with no coordinates state={} district={} villages={}",
                        districtKey.state(),
                        districtKey.district(),
                        districtVillages.size());
                continue;
            }

            VillageMaster anchor = representative.get();
            Optional<OpenMeteoForecast> forecastOptional = openMeteoClient.fetchForecast(
                    anchor.getLatitude(), anchor.getLongitude(), districtKey);
            if (forecastOptional.isEmpty()) {
                districtsSkipped++;
                villagesFailed += districtVillages.size();
                sleepBetweenRequests();
                continue;
            }

            List<WeatherReport> templateReports = buildReports(forecastOptional.get());
            if (templateReports.isEmpty()) {
                districtsSkipped++;
                villagesFailed += districtVillages.size();
                sleepBetweenRequests();
                continue;
            }

            for (VillageMaster village : districtVillages) {
                if (syncJobManager.isStopRequested(JOB_ID)) {
                    break;
                }
                try {
                    weatherReportStoreService.replaceVillageReports(
                            village.getId(), cloneReportsForVillage(templateReports, village.getId()));
                    villagesUpdated++;
                } catch (Exception ex) {
                    villagesFailed++;
                    log.error("Failed to store weather for village id={}", village.getId(), ex);
                }
            }

            districtsFetched++;
            log.info(
                    "Weather updated for district state={} district={} villages={} anchorVillageId={}",
                    districtKey.state(),
                    districtKey.district(),
                    districtVillages.size(),
                    anchor.getId());

            sleepBetweenRequests();
        }

        if (syncJobManager.isStopRequested(JOB_ID)) {
            log.info(
                    "Weather fetch stopped, districtsFetched={}, districtsSkipped={}, villagesUpdated={}, villagesFailed={}",
                    districtsFetched,
                    districtsSkipped,
                    villagesUpdated,
                    villagesFailed);
        } else {
            log.info(
                    "Weather fetch finished, districtsFetched={}, districtsSkipped={}, villagesUpdated={}, villagesFailed={}",
                    districtsFetched,
                    districtsSkipped,
                    villagesUpdated,
                    villagesFailed);
        }
    }

    public boolean fetchAndStoreForVillage(VillageMaster village) {
        try {
            Optional<OpenMeteoForecast> forecastOptional = openMeteoClient.fetchForecast(village);
            if (forecastOptional.isEmpty()) {
                return false;
            }

            List<WeatherReport> reports = buildReports(forecastOptional.get());
            if (reports.isEmpty()) {
                log.warn("No weather rows built for village id={}", village.getId());
                return false;
            }

            weatherReportStoreService.replaceVillageReports(
                    village.getId(), cloneReportsForVillage(reports, village.getId()));
            return true;
        } catch (Exception ex) {
            log.error("Weather fetch failed for village id={}", village.getId(), ex);
            return false;
        }
    }

    private Map<DistrictKey, List<VillageMaster>> groupByDistrict(List<VillageMaster> villages) {
        Map<DistrictKey, List<VillageMaster>> grouped = new LinkedHashMap<>();
        for (VillageMaster village : villages) {
            DistrictKey key = new DistrictKey(village.getState(), village.getDistrict());
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(village);
        }
        return grouped;
    }

    private Optional<VillageMaster> findRepresentative(List<VillageMaster> villages) {
        return villages.stream()
                .filter(v -> v.getLatitude() != null && v.getLongitude() != null)
                .findFirst();
    }

    private List<WeatherReport> buildReports(OpenMeteoForecast forecast) {
        DailyWeather daily = forecast.getDaily();
        if (daily == null || daily.getTime() == null || daily.getTime().isEmpty()) {
            return List.of();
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

        return reports;
    }

    private List<WeatherReport> cloneReportsForVillage(List<WeatherReport> templateReports, Long villageId) {
        List<WeatherReport> reports = new ArrayList<>(templateReports.size());
        for (WeatherReport template : templateReports) {
            WeatherReport report = new WeatherReport();
            report.setVillageId(villageId);
            report.setReportDate(template.getReportDate());
            report.setWeatherCode(template.getWeatherCode());
            report.setWeatherDescription(template.getWeatherDescription());
            report.setTemperatureMax(template.getTemperatureMax());
            report.setTemperatureMin(template.getTemperatureMin());
            report.setPrecipitationSum(template.getPrecipitationSum());
            report.setPrecipitationProbabilityMax(template.getPrecipitationProbabilityMax());
            report.setCurrentTemperature(template.getCurrentTemperature());
            report.setCurrentHumidity(template.getCurrentHumidity());
            report.setCurrentWindSpeed(template.getCurrentWindSpeed());
            report.setCurrentPrecipitation(template.getCurrentPrecipitation());
            report.setFetchedAt(template.getFetchedAt());
            reports.add(report);
        }
        return reports;
    }

    private void sleepBetweenRequests() {
        try {
            Thread.sleep(properties.getRequestDelayMs());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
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
