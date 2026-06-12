package com.kisansathi.wrapper.admin.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {

    private AdminDashboardStatsResponse stats;
    private List<AdminUserSummaryResponse> recentUsers;
    private List<AdminFarmSummaryResponse> recentFarms;
    private List<AdminVillageSummaryResponse> recentVillages;
    private List<AdminMarketSummaryResponse> recentMarkets;
}
