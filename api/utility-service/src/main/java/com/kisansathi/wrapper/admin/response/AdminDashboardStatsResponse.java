package com.kisansathi.wrapper.admin.response;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardStatsResponse {

    private long totalUsers;
    private long totalFarmers;
    private long totalAdmins;
    private long totalFarms;
    private long totalFarmCrops;
    private long totalFarmSoils;
    private long totalVillages;
    private long totalMarkets;
    private long totalMarketPrices;
    private long totalWeatherReports;
    private long totalCropRevenueHistory;
    private LocalDate latestMarketPriceDate;
}
