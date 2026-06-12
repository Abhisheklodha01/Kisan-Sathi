package com.kisansathi.service;

import com.kisansathi.client.DataGovClient;
import com.kisansathi.config.DataGovProperties;
import com.kisansathi.dto.DataGovRecordDto;
import com.kisansathi.dto.SyncResult;
import com.kisansathi.entity.MarketPrice;
import com.kisansathi.exception.DataGovSyncException;
import com.kisansathi.util.DataGovValueParser;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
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
    private final DataGovProperties properties;

    public MarketPriceSyncService(
            DataGovClient dataGovClient,
            MarketPriceStoreService marketPriceStoreService,
            SyncJobManager syncJobManager,
            DataGovProperties properties) {
        this.dataGovClient = dataGovClient;
        this.marketPriceStoreService = marketPriceStoreService;
        this.syncJobManager = syncJobManager;
        this.properties = properties;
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
        long[] totalFetched = {0};
        long[] totalInserted = {0};
        long[] failedRecords = {0};
        List<MarketPrice> pendingBatch = new ArrayList<>(properties.getBatchSize());
        AtomicBoolean clearedExisting = new AtomicBoolean(false);

        try {
            log.info("Market price sync started");

            Consumer<List<DataGovRecordDto>> pageProcessor = pageRecords -> {
                totalFetched[0] += pageRecords.size();
                for (DataGovRecordDto record : pageRecords) {
                    if (syncJobManager.isStopRequested(jobId)) {
                        return;
                    }
                    try {
                        MarketPrice price = toEntity(record);
                        if (price == null) {
                            failedRecords[0]++;
                            continue;
                        }
                        pendingBatch.add(price);
                        if (pendingBatch.size() >= properties.getBatchSize()) {
                            totalInserted[0] += flushBatch(pendingBatch, clearedExisting);
                        }
                    } catch (Exception ex) {
                        failedRecords[0]++;
                        log.debug("Failed to transform market price record market={}", record.getMarket(), ex);
                    }
                }
            };

            dataGovClient.forEachPage(pageProcessor, () -> !syncJobManager.isStopRequested(jobId));
            totalInserted[0] += flushBatch(pendingBatch, clearedExisting);

            long executionTimeMs = System.currentTimeMillis() - startedAt;
            if (syncJobManager.isStopRequested(jobId)) {
                log.info("Market price sync stopped by user");
            }

            SyncResult result = SyncResult.builder()
                    .totalRecordsFetched(totalFetched[0])
                    .insertedRecords(totalInserted[0])
                    .failedRecords(failedRecords[0])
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
            log.error(
                    "Market price sync failed fetchedSoFar={} insertedSoFar={} executionTimeMs={}",
                    totalFetched[0],
                    totalInserted[0],
                    executionTimeMs,
                    ex);
            throw new DataGovSyncException("Market price sync failed", ex);
        }
    }

    private long flushBatch(List<MarketPrice> pendingBatch, AtomicBoolean clearedExisting) {
        if (pendingBatch.isEmpty()) {
            return 0;
        }
        if (clearedExisting.compareAndSet(false, true)) {
            marketPriceStoreService.deleteAll();
        }
        long inserted = marketPriceStoreService.saveBatch(new ArrayList<>(pendingBatch));
        pendingBatch.clear();
        return inserted;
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
