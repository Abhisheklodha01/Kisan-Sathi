package com.kisansathi.service;

import com.kisansathi.client.DataGovClient;
import com.kisansathi.dto.DataGovRecordDto;
import com.kisansathi.dto.SyncResult;
import com.kisansathi.entity.MarketPrice;
import com.kisansathi.exception.DataGovSyncException;
import com.kisansathi.util.DataGovValueParser;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MarketPriceSyncService {

    public static final String JOB_ID = "market-prices";

    private static final String MARKET_TYPE_APMC = "APMC";
    private static final String SOURCE_DATA_GOV = "DATA_GOV";

    private final DataGovClient dataGovClient;
    private final MarketPriceStoreService marketPriceStoreService;
    private final SyncJobManager syncJobManager;

    public MarketPriceSyncService(
            DataGovClient dataGovClient,
            MarketPriceStoreService marketPriceStoreService,
            SyncJobManager syncJobManager) {
        this.dataGovClient = dataGovClient;
        this.marketPriceStoreService = marketPriceStoreService;
        this.syncJobManager = syncJobManager;
    }

    public SyncResult syncMarketPrices() {
        return syncMarketPrices(JOB_ID);
    }

    @Async("backgroundSyncExecutor")
    public void syncMarketPricesAsync() {
        if (syncJobManager.isRunning(JOB_ID)) {
            log.info("Market price sync already running");
            return;
        }
        syncJobManager.markStarted(JOB_ID);
        try {
            syncMarketPrices(JOB_ID);
        } catch (Exception ex) {
            log.error("Market price sync failed", ex);
        } finally {
            syncJobManager.markFinished(JOB_ID);
        }
    }

    public SyncResult syncMarketPrices(String jobId) {
        long startedAt = System.currentTimeMillis();
        long failedRecords = 0;

        try {
            List<DataGovRecordDto> records = dataGovClient.fetchAllRecords(
                    () -> !syncJobManager.isStopRequested(jobId));
            List<MarketPrice> prices = new ArrayList<>(records.size());

            for (DataGovRecordDto record : records) {
                if (syncJobManager.isStopRequested(jobId)) {
                    log.info("Market price sync stopped by user during transform");
                    break;
                }
                try {
                    MarketPrice price = toEntity(record);
                    if (price != null) {
                        prices.add(price);
                    } else {
                        failedRecords++;
                    }
                } catch (Exception ex) {
                    failedRecords++;
                    log.debug("Failed to transform market price record market={}", record.getMarket(), ex);
                }
            }

            long inserted = marketPriceStoreService.replaceAll(prices);
            long executionTimeMs = System.currentTimeMillis() - startedAt;
            if (syncJobManager.isStopRequested(jobId)) {
                log.info("Market price sync stopped by user");
            }

            SyncResult result = SyncResult.builder()
                    .totalRecordsFetched(records.size())
                    .insertedRecords(inserted)
                    .failedRecords(failedRecords)
                    .uniqueRecords(0)
                    .executionTimeMs(executionTimeMs)
                    .build();

            log.info(
                    "Market price sync completed totalFetched={} inserted={} failed={} executionTimeMs={}",
                    result.getTotalRecordsFetched(),
                    result.getInsertedRecords(),
                    result.getFailedRecords(),
                    result.getExecutionTimeMs());

            return result;
        } catch (Exception ex) {
            long executionTimeMs = System.currentTimeMillis() - startedAt;
            log.error("Market price sync failed executionTimeMs={}", executionTimeMs, ex);
            throw new DataGovSyncException("Market price sync failed", ex);
        }
    }

    private MarketPrice toEntity(DataGovRecordDto record) {
        String marketName = DataGovValueParser.normalizeText(record.getMarket());
        if (marketName == null) {
            return null;
        }

        return MarketPrice.builder()
                .state(DataGovValueParser.normalizeText(record.getState()))
                .district(DataGovValueParser.normalizeText(record.getDistrict()))
                .marketName(marketName)
                .marketType(MARKET_TYPE_APMC)
                .commodity(DataGovValueParser.normalizeText(record.getCommodity()))
                .variety(DataGovValueParser.normalizeText(record.getVariety()))
                .grade(DataGovValueParser.normalizeText(record.getGrade()))
                .minPrice(DataGovValueParser.parsePrice(record.getMinPrice()))
                .modalPrice(DataGovValueParser.parsePrice(record.getModalPrice()))
                .maxPrice(DataGovValueParser.parsePrice(record.getMaxPrice()))
                .priceDate(DataGovValueParser.parseDate(record.getArrivalDate()))
                .source(SOURCE_DATA_GOV)
                .build();
    }
}
