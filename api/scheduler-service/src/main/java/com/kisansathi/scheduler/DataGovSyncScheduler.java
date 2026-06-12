package com.kisansathi.scheduler;

import com.kisansathi.exception.DataGovSyncException;
import com.kisansathi.service.DataGovSyncOrchestrator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DataGovSyncScheduler {

    private final DataGovSyncOrchestrator dataGovSyncOrchestrator;

    public DataGovSyncScheduler(DataGovSyncOrchestrator dataGovSyncOrchestrator) {
        this.dataGovSyncOrchestrator = dataGovSyncOrchestrator;
    }

    @Scheduled(
            cron = "${data-gov.sync-cron:0 0 2 * * *}",
            zone = "${data-gov.timezone:Asia/Kolkata}")
    public void syncDataGovDaily() {
        log.info("Data.gov daily sync job triggered");
        try {
            dataGovSyncOrchestrator.syncMarketMasterThenPrices();
        } catch (DataGovSyncException ex) {
            log.error("Data.gov daily sync job failed", ex);
        }
    }
}
