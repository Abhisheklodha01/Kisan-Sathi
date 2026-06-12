package com.kisansathi.service;

import com.kisansathi.entity.WeatherReport;
import com.kisansathi.wrapper.weather.request.WeatherReportSearchRequest;
import java.time.LocalDate;
import java.util.List;

public interface WeatherReportService {

    List<WeatherReport> getForecastByVillageId(Long villageId);

    WeatherReport getTodayByVillageId(Long villageId);

    List<WeatherReport> getWeatherReportsByVillageId(Long villageId);

    WeatherReport getWeatherReportByVillageIdAndDate(Long villageId, LocalDate date);

    List<WeatherReport> getWeatherReportsByVillageName(String villageName, LocalDate startDate, LocalDate endDate);

    List<WeatherReport> getWeatherReportsByDistrict(String district, LocalDate startDate, LocalDate endDate);

    List<WeatherReport> getWeatherReportsByTaluka(String taluka, LocalDate startDate, LocalDate endDate);

    List<WeatherReport> getWeatherReportsByState(String state, LocalDate startDate, LocalDate endDate);

    List<WeatherReport> getWeatherReportsByDate(LocalDate date);

    List<WeatherReport> searchWeatherReports(WeatherReportSearchRequest request);
}
