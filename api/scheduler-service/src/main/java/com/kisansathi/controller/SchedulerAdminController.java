package com.kisansathi.controller;

import com.kisansathi.service.DataGovSyncOrchestrator;
import com.kisansathi.service.MarketMasterSyncService;
import com.kisansathi.service.MarketPriceSyncService;
import com.kisansathi.dto.SyncResult;
import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.VillageGeocodingService;
import com.kisansathi.service.WeatherFetchService;
import com.kisansathi.wrapper.response.SyncJobResponse;
import org.springframework.web.bind.annotation.PostMapping;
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

    public SchedulerAdminController(
            DataGovSyncOrchestrator dataGovSyncOrchestrator,
            MarketMasterSyncService marketMasterSyncService,
            MarketPriceSyncService marketPriceSyncService,
            VillageGeocodingService villageGeocodingService,
            WeatherFetchService weatherFetchService) {
        this.dataGovSyncOrchestrator = dataGovSyncOrchestrator;
        this.marketMasterSyncService = marketMasterSyncService;
        this.marketPriceSyncService = marketPriceSyncService;
        this.villageGeocodingService = villageGeocodingService;
        this.weatherFetchService = weatherFetchService;
    }

    @PostMapping("/data-gov")
    public ResponseModel<SyncJobResponse> syncDataGov() {
        dataGovSyncOrchestrator.syncMarketMasterThenPrices();
        return ResponseModel.success(
                "Market master and market price sync completed",
                SyncJobResponse.completed("data-gov"));
    }

    @PostMapping("/market-master")
    public ResponseModel<SyncJobResponse> syncMarketMaster() {
        SyncResult result = marketMasterSyncService.syncMarketMaster();
        return ResponseModel.success(
                "Market master sync completed",
                SyncJobResponse.fromSyncResult("market-master", result));
    }

    @PostMapping("/market-prices")
    public ResponseModel<SyncJobResponse> syncMarketPrices() {
        SyncResult result = marketPriceSyncService.syncMarketPrices();
        return ResponseModel.success(
                "Market price sync completed",
                SyncJobResponse.fromSyncResult("market-prices", result));
    }

    @PostMapping("/village-geocoding")
    public ResponseModel<SyncJobResponse> syncVillageGeocoding() {
        villageGeocodingService.processAllPendingAsync();
        return ResponseModel.success(
                "Village geocoding started in background",
                SyncJobResponse.started("village-geocoding"));
    }

    @PostMapping("/weather")
    public ResponseModel<SyncJobResponse> syncWeather() {
        weatherFetchService.fetchAndStoreAllAsync();
        return ResponseModel.success(
                "Weather fetch started in background",
                SyncJobResponse.started("weather"));
    }
}
