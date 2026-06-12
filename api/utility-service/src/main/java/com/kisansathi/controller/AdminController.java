package com.kisansathi.controller;

import com.kisansathi.model.ResponseModel;
import com.kisansathi.security.AdminRoleVerifier;
import com.kisansathi.service.AdminService;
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
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;
    private final AdminRoleVerifier adminRoleVerifier;

    public AdminController(AdminService adminService, AdminRoleVerifier adminRoleVerifier) {
        this.adminService = adminService;
        this.adminRoleVerifier = adminRoleVerifier;
    }

    @GetMapping("/dashboard")
    public ResponseModel<AdminDashboardResponse> getDashboard(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "10") int limit) {
        adminRoleVerifier.requireAdmin(request);
        AdminDashboardResponse dashboard = adminService.getDashboard(limit);
        return ResponseModel.success("Admin dashboard fetched successfully", dashboard);
    }

    @GetMapping("/stats")
    public ResponseModel<AdminDashboardStatsResponse> getStats(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success("Admin stats fetched successfully", adminService.getStats());
    }

    @GetMapping("/users")
    public ResponseModel<List<AdminUserSummaryResponse>> getUsers(
            HttpServletRequest request,
            @RequestParam(required = false) String role,
            @RequestParam(required = false, defaultValue = "100") int limit,
            @RequestParam(required = false, defaultValue = "0") int offset) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success(
                "Users fetched successfully", adminService.getUsers(role, limit, offset));
    }

    @GetMapping("/farms")
    public ResponseModel<List<AdminFarmSummaryResponse>> getFarms(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "100") int limit,
            @RequestParam(required = false, defaultValue = "0") int offset) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success("Farms fetched successfully", adminService.getFarms(limit, offset));
    }

    @GetMapping("/villages")
    public ResponseModel<List<AdminVillageSummaryResponse>> getVillages(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "100") int limit,
            @RequestParam(required = false, defaultValue = "0") int offset) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success(
                "Villages fetched successfully", adminService.getVillages(limit, offset));
    }

    @GetMapping("/markets")
    public ResponseModel<List<AdminMarketSummaryResponse>> getMarkets(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "100") int limit,
            @RequestParam(required = false, defaultValue = "0") int offset) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success(
                "Markets fetched successfully", adminService.getMarkets(limit, offset));
    }

    @GetMapping("/farm-crops")
    public ResponseModel<List<AdminFarmCropSummaryResponse>> getFarmCrops(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "100") int limit,
            @RequestParam(required = false, defaultValue = "0") int offset) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success(
                "Farm crops fetched successfully", adminService.getFarmCrops(limit, offset));
    }

    @GetMapping("/market-prices")
    public ResponseModel<List<AdminMarketPriceSummaryResponse>> getMarketPrices(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "100") int limit,
            @RequestParam(required = false, defaultValue = "0") int offset) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success(
                "Market prices fetched successfully", adminService.getMarketPrices(limit, offset));
    }

    @GetMapping("/weather-reports")
    public ResponseModel<List<AdminWeatherReportSummaryResponse>> getWeatherReports(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "100") int limit,
            @RequestParam(required = false, defaultValue = "0") int offset) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success(
                "Weather reports fetched successfully", adminService.getWeatherReports(limit, offset));
    }

    @GetMapping("/crop-revenue")
    public ResponseModel<List<AdminCropRevenueSummaryResponse>> getCropRevenue(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "100") int limit,
            @RequestParam(required = false, defaultValue = "0") int offset) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success(
                "Crop revenue history fetched successfully",
                adminService.getCropRevenueHistory(limit, offset));
    }
}
