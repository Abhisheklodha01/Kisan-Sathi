package com.kisansathi.service;

import com.kisansathi.client.DataGovClient;
import com.kisansathi.dto.DataGovRecordDto;
import com.kisansathi.dto.MarketKey;
import com.kisansathi.dto.SyncResult;
import com.kisansathi.entity.MarketMaster;
import com.kisansathi.exception.DataGovSyncException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MarketMasterSyncService {

    public static final String JOB_ID = "market-master";

    private final DataGovClient dataGovClient;
    private final MarketMasterStoreService marketMasterStoreService;
    private final SyncJobManager syncJobManager;

    public MarketMasterSyncService(
            DataGovClient dataGovClient,
            MarketMasterStoreService marketMasterStoreService,
            SyncJobManager syncJobManager) {
        this.dataGovClient = dataGovClient;
        this.marketMasterStoreService = marketMasterStoreService;
        this.syncJobManager = syncJobManager;
    }

    public SyncResult syncMarketMaster() {
        return syncMarketMaster(JOB_ID);
    }

    @Async("backgroundSyncExecutor")
    public void syncMarketMasterAsync() {
        if (syncJobManager.isRunning(JOB_ID)) {
            log.info("Market master sync already running");
            return;
        }
        syncJobManager.markStarted(JOB_ID);
        try {
            syncMarketMaster(JOB_ID);
        } catch (Exception ex) {
            log.error("Market master sync failed", ex);
        } finally {
            syncJobManager.markFinished(JOB_ID);
        }
    }

    public SyncResult syncMarketMaster(String jobId) {
        long startedAt = System.currentTimeMillis();
        Set<MarketKey> seenMarkets = new HashSet<>();
        long[] totalFetched = {0};
        long[] totalInserted = {0};

        try {
            log.info("Market master sync started");
            AtomicBoolean clearedExisting = new AtomicBoolean(false);

            Consumer<List<DataGovRecordDto>> pageProcessor = pageRecords -> {
                totalFetched[0] += pageRecords.size();
                List<MarketMaster> pageMarkets = new ArrayList<>();

                for (DataGovRecordDto record : pageRecords) {
                    MarketKey key = MarketKey.fromRecord(record);
                    if (key.isValid() && seenMarkets.add(key)) {
                        pageMarkets.add(toEntity(key));
                    }
                }

                if (!pageMarkets.isEmpty()) {
                    if (clearedExisting.compareAndSet(false, true)) {
                        marketMasterStoreService.deleteAll();
                    }
                    long inserted = marketMasterStoreService.saveBatch(pageMarkets);
                    totalInserted[0] += inserted;
                    log.info(
                            "Market master page persisted inserted={} uniqueSoFar={} fetchedSoFar={}",
                            inserted,
                            seenMarkets.size(),
                            totalFetched[0]);
                }
            };

            dataGovClient.forEachPage(
                    pageProcessor,
                    () -> !syncJobManager.isStopRequested(jobId));

            long executionTimeMs = System.currentTimeMillis() - startedAt;
            if (syncJobManager.isStopRequested(jobId)) {
                log.info("Market master sync stopped by user");
            }
            SyncResult result = SyncResult.builder()
                    .totalRecordsFetched(totalFetched[0])
                    .uniqueRecords(seenMarkets.size())
                    .insertedRecords(totalInserted[0])
                    .failedRecords(0)
                    .executionTimeMs(executionTimeMs)
                    .build();

            log.info(
                    "Market master sync completed totalFetched={} uniqueMarkets={} inserted={} executionTimeMs={}",
                    result.getTotalRecordsFetched(),
                    result.getUniqueRecords(),
                    result.getInsertedRecords(),
                    result.getExecutionTimeMs());

            return result;
        } catch (Exception ex) {
            long executionTimeMs = System.currentTimeMillis() - startedAt;
            log.error(
                    "Market master sync failed fetchedSoFar={} insertedSoFar={} executionTimeMs={}",
                    totalFetched[0],
                    totalInserted[0],
                    executionTimeMs,
                    ex);
            throw new DataGovSyncException("Market master sync failed", ex);
        }
    }

    private MarketMaster toEntity(MarketKey key) {
        return MarketMaster.builder()
                .state(key.state())
                .district(key.district())
                .marketName(key.marketName())
                .build();
    }
}
