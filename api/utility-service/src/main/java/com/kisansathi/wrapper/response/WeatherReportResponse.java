package com.kisansathi.wrapper.response;

import com.kisansathi.entity.WeatherReport;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherReportResponse {

    private Long id;
    private Long villageId;
    private LocalDate reportDate;
    private Integer weatherCode;
    private String weatherDescription;
    private BigDecimal temperatureMax;
    private BigDecimal temperatureMin;
    private BigDecimal precipitationSum;
    private Integer precipitationProbabilityMax;
    private BigDecimal currentTemperature;
    private Integer currentHumidity;
    private BigDecimal currentWindSpeed;
    private BigDecimal currentPrecipitation;
    private LocalDateTime fetchedAt;

    public static WeatherReportResponse from(WeatherReport report) {
        return WeatherReportResponse.builder()
                .id(report.getId())
                .villageId(report.getVillageId())
                .reportDate(report.getReportDate())
                .weatherCode(report.getWeatherCode())
                .weatherDescription(report.getWeatherDescription())
                .temperatureMax(report.getTemperatureMax())
                .temperatureMin(report.getTemperatureMin())
                .precipitationSum(report.getPrecipitationSum())
                .precipitationProbabilityMax(report.getPrecipitationProbabilityMax())
                .currentTemperature(report.getCurrentTemperature())
                .currentHumidity(report.getCurrentHumidity())
                .currentWindSpeed(report.getCurrentWindSpeed())
                .currentPrecipitation(report.getCurrentPrecipitation())
                .fetchedAt(report.getFetchedAt())
                .build();
    }
}
