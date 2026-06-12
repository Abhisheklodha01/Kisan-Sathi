package com.kisansathi.controller;

import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.AnalyticsService;
import com.kisansathi.wrapper.analytics.request.AnalyticsDashboardRequest;
import com.kisansathi.wrapper.analytics.response.AnalyticsDashboardResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/public/dashboard")
    public ResponseModel<AnalyticsDashboardResponse> getPublicDashboard(
            @ModelAttribute AnalyticsDashboardRequest request) {
        AnalyticsDashboardResponse dashboard = analyticsService.getPublicDashboard(request);
        return ResponseModel.success("Public analytics dashboard fetched successfully", dashboard);
    }

    @GetMapping("/user/dashboard")
    public ResponseModel<AnalyticsDashboardResponse> getUserDashboard(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) List<String> crops,
            @RequestParam(required = false) Integer trendDays) {
        AnalyticsDashboardRequest request = new AnalyticsDashboardRequest();
        request.setState(state);
        request.setDistrict(district);
        request.setCrops(crops);
        request.setTrendDays(trendDays);
        AnalyticsDashboardResponse dashboard = analyticsService.getUserDashboard(request);
        return ResponseModel.success("User analytics dashboard fetched successfully", dashboard);
    }

}
