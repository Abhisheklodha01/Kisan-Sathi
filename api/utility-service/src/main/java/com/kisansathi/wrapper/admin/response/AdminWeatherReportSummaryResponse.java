package com.kisansathi.wrapper.admin.response;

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
public class AdminWeatherReportSummaryResponse {

    private Long id;
    private Long villageId;
    private String villageName;
    private String district;
    private String state;
    private LocalDate reportDate;
    private String weatherDescription;
    private BigDecimal temperatureMax;
    private BigDecimal temperatureMin;
    private BigDecimal precipitationSum;
}
