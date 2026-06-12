package com.kisansathi.service;

import com.kisansathi.wrapper.admin.response.AdminCropRevenueSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminDashboardResponse;
import com.kisansathi.wrapper.admin.response.AdminDashboardStatsResponse;
import com.kisansathi.wrapper.admin.response.AdminFarmCropSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminFarmSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminMarketPriceSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminMarketSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminUserSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminVillageSummaryResponse;
import com.kisansathi.wrapper.admin.response.AdminWeatherReportSummaryResponse;
import java.util.List;

public interface AdminService {

    AdminDashboardResponse getDashboard(int listLimit);

    AdminDashboardStatsResponse getStats();

    List<AdminUserSummaryResponse> getUsers(String role, int limit, int offset);

    List<AdminFarmSummaryResponse> getFarms(int limit, int offset);

    List<AdminVillageSummaryResponse> getVillages(int limit, int offset);

    List<AdminMarketSummaryResponse> getMarkets(int limit, int offset);

    List<AdminFarmCropSummaryResponse> getFarmCrops(int limit, int offset);

    List<AdminMarketPriceSummaryResponse> getMarketPrices(int limit, int offset);

    List<AdminWeatherReportSummaryResponse> getWeatherReports(int limit, int offset);

    List<AdminCropRevenueSummaryResponse> getCropRevenueHistory(int limit, int offset);
}
