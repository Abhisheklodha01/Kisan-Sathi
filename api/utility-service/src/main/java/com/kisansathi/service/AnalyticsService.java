package com.kisansathi.service;

import com.kisansathi.wrapper.analytics.request.AnalyticsDashboardRequest;
import com.kisansathi.wrapper.analytics.response.AnalyticsDashboardResponse;

public interface AnalyticsService {

    AnalyticsDashboardResponse getPublicDashboard(AnalyticsDashboardRequest request);

    AnalyticsDashboardResponse getUserDashboard(AnalyticsDashboardRequest request);
}
