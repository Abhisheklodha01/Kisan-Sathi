package com.kisansathi.wrapper.analytics.request;

import java.util.List;
import lombok.Data;

@Data
public class AnalyticsDashboardRequest {

    private String state;
    private String district;
    private List<String> crops;
    private Integer trendDays;
}
