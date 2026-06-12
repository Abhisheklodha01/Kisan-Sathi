package com.kisansathi.controller;

import com.kisansathi.model.ResponseModel;
import com.kisansathi.security.AdminRoleVerifier;
import com.kisansathi.service.DataGovSyncOrchestrator;
import com.kisansathi.service.MarketMasterSyncService;
import com.kisansathi.service.MarketPriceSyncService;
import com.kisansathi.service.SyncJobManager;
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
    private final WeatherFetchService weatherFetchService;
    private final SyncJobManager syncJobManager;
    private final AdminRoleVerifier adminRoleVerifier;

    public SchedulerAdminController(
            DataGovSyncOrchestrator dataGovSyncOrchestrator,
            MarketMasterSyncService marketMasterSyncService,
            MarketPriceSyncService marketPriceSyncService,
            WeatherFetchService weatherFetchService,
            SyncJobManager syncJobManager,
            AdminRoleVerifier adminRoleVerifier) {
        this.dataGovSyncOrchestrator = dataGovSyncOrchestrator;
        this.marketMasterSyncService = marketMasterSyncService;
        this.marketPriceSyncService = marketPriceSyncService;
        this.weatherFetchService = weatherFetchService;
        this.syncJobManager = syncJobManager;
        this.adminRoleVerifier = adminRoleVerifier;
    }

    @PostMapping("/data-gov")
    public ResponseModel<SyncJobResponse> syncDataGov(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        if (syncJobManager.isRunning(DataGovSyncOrchestrator.JOB_ID)) {
            return ResponseModel.success(
                    "Market data sync already running",
                    SyncJobResponse.builder()
                            .job(DataGovSyncOrchestrator.JOB_ID)
                            .status("running")
                            .build());
        }
        dataGovSyncOrchestrator.syncMarketMasterThenPricesAsync();
        return ResponseModel.success(
                "Market master and market price sync started in background",
                SyncJobResponse.started(DataGovSyncOrchestrator.JOB_ID));
    }

    @PostMapping("/market-master")
    public ResponseModel<SyncJobResponse> syncMarketMaster(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        if (syncJobManager.isRunning(MarketMasterSyncService.JOB_ID)) {
            return ResponseModel.success(
                    "Market master sync already running",
                    SyncJobResponse.builder()
                            .job(MarketMasterSyncService.JOB_ID)
                            .status("running")
                            .build());
        }
        marketMasterSyncService.syncMarketMasterAsync();
        return ResponseModel.success(
                "Market master sync started in background",
                SyncJobResponse.started(MarketMasterSyncService.JOB_ID));
    }

    @PostMapping("/market-prices")
    public ResponseModel<SyncJobResponse> syncMarketPrices(HttpServletRequest request) {
        adminRoleVerifier.requireAdmin(request);
        if (syncJobManager.isRunning(MarketPriceSyncService.JOB_ID)) {
            return ResponseModel.success(
                    "Market price sync already running",
                    SyncJobResponse.builder()
                            .job(MarketPriceSyncService.JOB_ID)
                            .status("running")
                            .build());
        }
        marketPriceSyncService.syncMarketPricesAsync();
        return ResponseModel.success(
                "Market price sync started in background",
                SyncJobResponse.started(MarketPriceSyncService.JOB_ID));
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
