package com.kisansathi.service;

import com.kisansathi.dto.SyncResult;
import com.kisansathi.exception.DataGovSyncException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DataGovSyncOrchestrator {

    private final MarketMasterSyncService marketMasterSyncService;
    private final MarketPriceSyncService marketPriceSyncService;

    public DataGovSyncOrchestrator(
            MarketMasterSyncService marketMasterSyncService,
            MarketPriceSyncService marketPriceSyncService) {
        this.marketMasterSyncService = marketMasterSyncService;
        this.marketPriceSyncService = marketPriceSyncService;
    }

    public void syncMarketMasterThenPrices() {
        log.info("Data.gov sync pipeline started");
        try {
            SyncResult marketMasterResult = marketMasterSyncService.syncMarketMaster();
            log.info(
                    "Market master sync finished, starting market price sync inserted={}",
                    marketMasterResult.getInsertedRecords());

            SyncResult marketPriceResult = marketPriceSyncService.syncMarketPrices();
            log.info(
                    "Data.gov sync pipeline completed marketMasterInserted={} marketPriceInserted={}",
                    marketMasterResult.getInsertedRecords(),
                    marketPriceResult.getInsertedRecords());
        } catch (DataGovSyncException ex) {
            log.error("Data.gov sync pipeline failed", ex);
            throw ex;
        }
    }
}
