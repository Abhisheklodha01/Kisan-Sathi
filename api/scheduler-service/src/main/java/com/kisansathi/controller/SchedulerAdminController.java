package com.kisansathi.controller;

import com.kisansathi.dto.SyncResult;
import com.kisansathi.model.ResponseModel;
import com.kisansathi.security.AdminRoleVerifier;
import com.kisansathi.service.DataGovSyncOrchestrator;
import com.kisansathi.service.MarketMasterSyncService;
import com.kisansathi.service.MarketPriceSyncService;
import com.kisansathi.service.SyncJobManager;
import com.kisansathi.service.VillageGeocodingService;
import com.kisansathi.service.WeatherFetchService;
import com.kisansathi.wrapper.request.StopSyncRequest;
import com.kisansathi.wrapper.response.SyncJobResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/sync")
public class SchedulerAdminController {

    private final DataGovSyncOrchestrator dataGovSyncOrchestrator;
    private final MarketMasterSyncService marketMasterSyncService;
    private final MarketPriceSyncService marketPriceSyncService;
    private final VillageGeocodingService villageGeocodingService;
    private final WeatherFetchService weatherFetchService;
    private final SyncJobManager syncJobManager;
    private final AdminRoleVerifier adminRoleVerifier;

    public SchedulerAdminController(
            DataGovSyncOrchestrator dataGovSyncOrchestrator,
            MarketMasterSyncService marketMasterSyncService,
            MarketPriceSyncService marketPriceSyncService,
            VillageGeocodingService villageGeocodingService,
            WeatherFetchService weatherFetchService,
            SyncJobManager syncJobManager,
            AdminRoleVerifier adminRoleVerifier) {
        this.dataGovSyncOrchestrator = dataGovSyncOrchestrator;
        this.marketMasterSyncService = marketMasterSyncService;
        this.marketPriceSyncService = marketPriceSyncService;
        this.villageGeocodingService = villageGeocodingService;
        this.weatherFetchService = weatherFetchService;
        this.syncJobManager = syncJobManager;
        this.adminRoleVerifier = adminRoleVerifier;
    }

    @PostMapping("/data-gov")
    public ResponseModel<SyncJobResponse> syncDataGov(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        boolean stopped = dataGovSyncOrchestrator.syncMarketMasterThenPrices();
        String status = stopped ? "stopped" : "completed";
        return ResponseModel.success(
                "Market master and market price sync " + status,
                SyncJobResponse.builder()
                        .job(DataGovSyncOrchestrator.JOB_ID)
                        .status(status)
                        .build());
    }

    @PostMapping("/market-master")
    public ResponseModel<SyncJobResponse> syncMarketMaster(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        String jobId = "market-master";
        syncJobManager.markStarted(jobId);
        try {
            SyncResult result = marketMasterSyncService.syncMarketMaster(jobId);
            String status = syncJobManager.isStopRequested(jobId) ? "stopped" : "completed";
            return ResponseModel.success(
                    "Market master sync " + status,
                    SyncJobResponse.fromSyncResult(jobId, result).toBuilder().status(status).build());
        } finally {
            syncJobManager.markFinished(jobId);
        }
    }

    @PostMapping("/market-prices")
    public ResponseModel<SyncJobResponse> syncMarketPrices(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        String jobId = "market-prices";
        syncJobManager.markStarted(jobId);
        try {
            SyncResult result = marketPriceSyncService.syncMarketPrices(jobId);
            String status = syncJobManager.isStopRequested(jobId) ? "stopped" : "completed";
            return ResponseModel.success(
                    "Market price sync " + status,
                    SyncJobResponse.fromSyncResult(jobId, result).toBuilder().status(status).build());
        } finally {
            syncJobManager.markFinished(jobId);
        }
    }

    @PostMapping("/village-geocoding")
    public ResponseModel<SyncJobResponse> syncVillageGeocoding(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        villageGeocodingService.processAllPendingAsync();
        return ResponseModel.success(
                "Village geocoding started in background",
                SyncJobResponse.started(VillageGeocodingService.JOB_ID));
    }

    @PostMapping("/weather")
    public ResponseModel<SyncJobResponse> syncWeather(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        weatherFetchService.fetchAndStoreAllAsync();
        return ResponseModel.success(
                "Weather fetch started in background",
                SyncJobResponse.started(WeatherFetchService.JOB_ID));
    }

    @PostMapping("/stop")
    public ResponseModel<SyncJobResponse> stopSync(
            HttpServletRequest request,
            @RequestBody(required = false) StopSyncRequest body) {
        adminRoleVerifier.requireAdmin(request);

        String job = body == null ? null : body.getJob();
        if (!StringUtils.hasText(job)) {
            syncJobManager.requestStopAll();
            return ResponseModel.success(
                    "Stop requested for all running sync jobs",
                    SyncJobResponse.stopRequested("all"));
        }

        String jobId = job.trim();
        if (!syncJobManager.isRunning(jobId)) {
            return ResponseModel.success(
                    "No running sync job for id=" + jobId,
                    SyncJobResponse.builder().job(jobId).status("not_running").build());
        }

        syncJobManager.requestStop(jobId);
        return ResponseModel.success(
                "Stop requested for sync job " + jobId,
                SyncJobResponse.stopRequested(jobId));
    }

    @GetMapping("/status")
    public ResponseModel<List<String>> syncStatus(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        return ResponseModel.success(
                "Running sync jobs",
                syncJobManager.getRunningJobs());
    }
}
