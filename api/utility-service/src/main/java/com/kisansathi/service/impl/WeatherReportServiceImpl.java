package com.kisansathi.service.impl;

import com.kisansathi.entity.WeatherReport;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.repository.WeatherReportRepository;
import com.kisansathi.service.WeatherReportService;
import com.kisansathi.wrapper.weather.request.WeatherReportSearchRequest;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class WeatherReportServiceImpl implements WeatherReportService {

    @Autowired
    private WeatherReportRepository weatherReportRepository;

    @Override
    public List<WeatherReport> getForecastByVillageId(Long villageId) {
        return getWeatherReportsByVillageId(villageId);
    }

    @Override
    public WeatherReport getTodayByVillageId(Long villageId) {
        return getWeatherReportByVillageIdAndDate(villageId, LocalDate.now());
    }

    @Override
    public List<WeatherReport> getWeatherReportsByVillageId(Long villageId) {
        return requireNonEmpty(
                weatherReportRepository.findByVillageIdOrderByReportDateDesc(villageId),
                ApiErrorCode.WEATHER_REPORT_NOT_FOUND_BY_VILLAGE_ID);
    }

    @Override
    public WeatherReport getWeatherReportByVillageIdAndDate(Long villageId, LocalDate date) {
        return weatherReportRepository.findByVillageIdAndReportDate(villageId, date)
                .orElseThrow(() -> new ApiException(
                        ApiErrorCode.NOT_FOUND,
                        ApiErrorCode.WEATHER_REPORT_NOT_FOUND_BY_VILLAGE_ID_AND_DATE));
    }

    @Override
    public List<WeatherReport> getWeatherReportsByVillageName(
            String villageName, LocalDate startDate, LocalDate endDate) {
        return requireNonEmpty(
                weatherReportRepository.findByVillageNameAndReportDateBetween(
                        villageName, startDate, endDate),
                ApiErrorCode.WEATHER_REPORT_NOT_FOUND);
    }

    @Override
    public List<WeatherReport> getWeatherReportsByDistrict(
            String district, LocalDate startDate, LocalDate endDate) {
        return requireNonEmpty(
                weatherReportRepository.findByDistrictAndReportDateBetween(
                        district, startDate, endDate),
                ApiErrorCode.WEATHER_REPORT_NOT_FOUND_BY_DISTRICT);
    }

    @Override
    public List<WeatherReport> getWeatherReportsByTaluka(
            String taluka, LocalDate startDate, LocalDate endDate) {
        return requireNonEmpty(
                weatherReportRepository.findByTalukaAndReportDateBetween(
                        taluka, startDate, endDate),
                ApiErrorCode.WEATHER_REPORT_NOT_FOUND_BY_TALUKA);
    }

    @Override
    public List<WeatherReport> getWeatherReportsByState(
            String state, LocalDate startDate, LocalDate endDate) {
        return requireNonEmpty(
                weatherReportRepository.findByStateAndReportDateBetween(
                        state, startDate, endDate),
                ApiErrorCode.WEATHER_REPORT_NOT_FOUND_BY_STATE);
    }

    @Override
    public List<WeatherReport> getWeatherReportsByDate(LocalDate date) {
        return requireNonEmpty(
                weatherReportRepository.findByReportDateOrderByVillageIdAsc(date),
                ApiErrorCode.WEATHER_REPORT_NOT_FOUND_BY_DATE);
    }

    @Override
    public List<WeatherReport> searchWeatherReports(WeatherReportSearchRequest request) {
        if (request.getDate() != null) {
            return getWeatherReportsByDate(request.getDate());
        }

        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, ApiErrorCode.INVALID_WEATHER_SEARCH);
        }

        if (StringUtils.hasText(request.getVillageName())) {
            return getWeatherReportsByVillageName(
                    request.getVillageName(), request.getStartDate(), request.getEndDate());
        }
        if (StringUtils.hasText(request.getTaluka())) {
            return getWeatherReportsByTaluka(
                    request.getTaluka(), request.getStartDate(), request.getEndDate());
        }
        if (StringUtils.hasText(request.getDistrict())) {
            return getWeatherReportsByDistrict(
                    request.getDistrict(), request.getStartDate(), request.getEndDate());
        }
        if (StringUtils.hasText(request.getState())) {
            return getWeatherReportsByState(
                    request.getState(), request.getStartDate(), request.getEndDate());
        }

        throw new ApiException(ApiErrorCode.BAD_REQUEST, ApiErrorCode.INVALID_WEATHER_SEARCH);
    }

    private List<WeatherReport> requireNonEmpty(List<WeatherReport> reports, String message) {
        if (reports.isEmpty()) {
            throw new ApiException(ApiErrorCode.NOT_FOUND, message);
        }
        return reports;
    }
}
