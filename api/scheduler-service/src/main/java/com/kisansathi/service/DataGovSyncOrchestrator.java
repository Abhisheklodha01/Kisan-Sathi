package com.kisansathi.service;

import com.kisansathi.dto.SyncResult;
import com.kisansathi.exception.DataGovSyncException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DataGovSyncOrchestrator {

    public static final String JOB_ID = "data-gov";

    private final MarketMasterSyncService marketMasterSyncService;
    private final MarketPriceSyncService marketPriceSyncService;
    private final SyncJobManager syncJobManager;

    public DataGovSyncOrchestrator(
            MarketMasterSyncService marketMasterSyncService,
            MarketPriceSyncService marketPriceSyncService,
            SyncJobManager syncJobManager) {
        this.marketMasterSyncService = marketMasterSyncService;
        this.marketPriceSyncService = marketPriceSyncService;
        this.syncJobManager = syncJobManager;
    }

    @Async("backgroundSyncExecutor")
    public void syncMarketMasterThenPricesAsync() {
        if (syncJobManager.isRunning(JOB_ID)) {
            log.info("Data.gov sync pipeline already running");
            return;
        }
        syncJobManager.markStarted(JOB_ID);
        try {
            runPipeline();
        } catch (DataGovSyncException ex) {
            log.error("Data.gov sync pipeline failed", ex);
        } finally {
            syncJobManager.markFinished(JOB_ID);
        }
    }

    public boolean syncMarketMasterThenPrices() {
        syncJobManager.markStarted(JOB_ID);
        try {
            return runPipeline();
        } catch (DataGovSyncException ex) {
            log.error("Data.gov sync pipeline failed", ex);
            throw ex;
        } finally {
            syncJobManager.markFinished(JOB_ID);
        }
    }

    private boolean runPipeline() {
        log.info("Data.gov sync pipeline started");
        SyncResult marketMasterResult = marketMasterSyncService.syncMarketMaster(JOB_ID);
        log.info(
                "Market master sync finished, starting market price sync inserted={}",
                marketMasterResult.getInsertedRecords());

        if (syncJobManager.isStopRequested(JOB_ID)) {
            log.info("Data.gov sync pipeline stopped before market prices");
            return true;
        }

        SyncResult marketPriceResult = marketPriceSyncService.syncMarketPrices(JOB_ID);
        boolean stopped = syncJobManager.isStopRequested(JOB_ID);
        log.info(
                "Data.gov sync pipeline {} marketMasterInserted={} marketPriceInserted={}",
                stopped ? "stopped" : "completed",
                marketMasterResult.getInsertedRecords(),
                marketPriceResult.getInsertedRecords());
        return stopped;
    }
}
