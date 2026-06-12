package com.kisansathi.service;

import com.kisansathi.client.NominatimClient;
import com.kisansathi.client.NominatimClient.Coordinates;
import com.kisansathi.config.GeocodingProperties;
import com.kisansathi.entity.VillageMaster;
import com.kisansathi.repository.VillageRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
public class VillageGeocodingService {

    private final VillageRepository villageRepository;
    private final NominatimClient nominatimClient;
    private final GeocodingProperties properties;
    private final Executor geocodingExecutor;
    private final TransactionTemplate transactionTemplate;
    private final SyncJobManager syncJobManager;

    public static final String JOB_ID = "village-geocoding";

    public VillageGeocodingService(
            VillageRepository villageRepository,
            NominatimClient nominatimClient,
            GeocodingProperties properties,
            @Qualifier("geocodingExecutor") Executor geocodingExecutor,
            TransactionTemplate transactionTemplate,
            SyncJobManager syncJobManager) {
        this.villageRepository = villageRepository;
        this.nominatimClient = nominatimClient;
        this.properties = properties;
        this.geocodingExecutor = geocodingExecutor;
        this.transactionTemplate = transactionTemplate;
        this.syncJobManager = syncJobManager;
    }

    @Async("backgroundSyncExecutor")
    public void processAllPendingAsync() {
        processAllPending();
    }

    public void processBatch() {
        List<VillageMaster> villages = villageRepository.findVillagesWithoutCoordinates(
                PageRequest.of(0, properties.getBatchSize()));
        processBatchParallel(villages);
    }

    public void processAllPending() {
        syncJobManager.markStarted(JOB_ID);
        try {
            log.info("Geocoding full sync started");
            int batches = 0;
            while (!syncJobManager.isStopRequested(JOB_ID)) {
                List<VillageMaster> villages = villageRepository.findVillagesWithoutCoordinates(
                        PageRequest.of(0, properties.getBatchSize()));
                if (villages.isEmpty()) {
                    break;
                }
                batches++;
                processBatchParallel(villages);
            }
            if (syncJobManager.isStopRequested(JOB_ID)) {
                log.info("Geocoding full sync stopped, batches={}", batches);
            } else {
                log.info("Geocoding full sync finished, batches={}", batches);
            }
        } finally {
            syncJobManager.markFinished(JOB_ID);
        }
    }

    private void processBatchParallel(List<VillageMaster> villages) {
        if (villages.isEmpty()) {
            log.info("No villages pending geocoding");
            return;
        }

        log.info(
                "Geocoding batch started, villages={}, parallelism={}",
                villages.size(),
                properties.getParallelism());

        AtomicInteger updated = new AtomicInteger();
        AtomicInteger skipped = new AtomicInteger();

        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (VillageMaster village : villages) {
            if (syncJobManager.isStopRequested(JOB_ID)) {
                break;
            }
            futures.add(CompletableFuture.runAsync(
                    () -> {
                        if (syncJobManager.isStopRequested(JOB_ID)) {
                            return;
                        }
                        geocodeAndSave(village.getId(), updated, skipped);
                    },
                    geocodingExecutor));
        }

        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        log.info("Geocoding batch finished, updated={}, skipped={}", updated.get(), skipped.get());
    }

    private void geocodeAndSave(Long villageId, AtomicInteger updated, AtomicInteger skipped) {
        VillageMaster village = villageRepository.findById(villageId).orElse(null);
        if (village == null) {
            skipped.incrementAndGet();
            return;
        }

        Optional<Coordinates> coordinates = nominatimClient.geocode(village);
        if (coordinates.isEmpty()) {
            skipped.incrementAndGet();
            return;
        }

        Coordinates coords = coordinates.get();
        transactionTemplate.executeWithoutResult(status -> {
            VillageMaster managed = villageRepository.findById(villageId).orElseThrow();
            managed.setLatitude(coords.latitude());
            managed.setLongitude(coords.longitude());
            villageRepository.save(managed);
        });

        updated.incrementAndGet();
        log.debug(
                "Updated village id={} name={} lat={} lon={}",
                villageId,
                village.getVillageName(),
                coords.latitude(),
                coords.longitude());
    }
}
