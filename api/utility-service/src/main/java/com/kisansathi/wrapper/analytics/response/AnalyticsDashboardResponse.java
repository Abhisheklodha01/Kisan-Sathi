package com.kisansathi.wrapper.analytics.response;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsDashboardResponse {

    private LocalDate latestPriceDate;
    private String state;
    private String district;
    private List<TopMandiResponse> topMandis;
    private List<TopCropResponse> topCrops;
    private WeatherSummaryResponse weatherSummary;
}
