package com.kisansathi.wrapper.analytics.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherSummaryResponse {

    private LocalDate reportDate;
    private String state;
    private String district;
    private BigDecimal avgTemperatureMax;
    private BigDecimal avgTemperatureMin;
    private BigDecimal avgPrecipitation;
    private long villageReportCount;
}
