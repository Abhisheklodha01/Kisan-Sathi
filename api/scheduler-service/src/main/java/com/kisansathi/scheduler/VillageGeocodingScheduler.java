package com.kisansathi.scheduler;

import com.kisansathi.service.VillageGeocodingService;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class VillageGeocodingScheduler {

    private final VillageGeocodingService villageGeocodingService;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public VillageGeocodingScheduler(VillageGeocodingService villageGeocodingService) {
        this.villageGeocodingService = villageGeocodingService;
    }

    @Scheduled(
            cron = "${geocoding.cron:0 0 6 * * *}",
            zone = "${geocoding.timezone:Asia/Kolkata}")
    public void geocodeVillagesWithoutCoordinates() {
        if (!running.compareAndSet(false, true)) {
            log.info("Village geocoding job skipped, previous run still active");
            return;
        }

        try {
            log.info("Village geocoding job triggered");
            villageGeocodingService.processBatch();
        } finally {
            running.set(false);
        }
    }
}
