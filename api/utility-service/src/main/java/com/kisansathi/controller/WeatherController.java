package com.kisansathi.controller;

import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.WeatherReportService;
import com.kisansathi.wrapper.response.WeatherReportResponse;
import com.kisansathi.wrapper.weather.request.WeatherReportSearchRequest;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/weather")
public class WeatherController {

    private final WeatherReportService weatherReportService;

    public WeatherController(WeatherReportService weatherReportService) {
        this.weatherReportService = weatherReportService;
    }

    @GetMapping("/village/{villageId}/forecast")
    public ResponseModel<List<WeatherReportResponse>> getForecast(@PathVariable Long villageId) {
        List<WeatherReportResponse> forecast = weatherReportService.getForecastByVillageId(villageId).stream()
                .map(WeatherReportResponse::from)
                .toList();
        return ResponseModel.success("Weather forecast fetched successfully", forecast);
    }

    @GetMapping("/village/{villageId}/today")
    public ResponseModel<WeatherReportResponse> getToday(@PathVariable Long villageId) {
        WeatherReportResponse today = WeatherReportResponse.from(
                weatherReportService.getTodayByVillageId(villageId));
        return ResponseModel.success("Today's weather fetched successfully", today);
    }

    @GetMapping("/village/{villageId}/date/{date}")
    public ResponseModel<WeatherReportResponse> getByVillageAndDate(
            @PathVariable Long villageId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        WeatherReportResponse report = WeatherReportResponse.from(
                weatherReportService.getWeatherReportByVillageIdAndDate(villageId, date));
        return ResponseModel.success("Weather report fetched successfully", report);
    }

    @GetMapping("/search")
    public ResponseModel<List<WeatherReportResponse>> search(
            @ModelAttribute WeatherReportSearchRequest request) {
        List<WeatherReportResponse> reports = weatherReportService.searchWeatherReports(request).stream()
                .map(WeatherReportResponse::from)
                .toList();
        return ResponseModel.success("Weather reports fetched successfully", reports);
    }
}
