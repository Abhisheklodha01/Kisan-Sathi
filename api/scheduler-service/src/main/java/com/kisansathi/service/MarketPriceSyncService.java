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
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MarketPriceSyncService {

    private static final String MARKET_TYPE_APMC = "APMC";
    private static final String SOURCE_DATA_GOV = "DATA_GOV";

    private final DataGovClient dataGovClient;
    private final MarketPriceStoreService marketPriceStoreService;

    public MarketPriceSyncService(
            DataGovClient dataGovClient,
            MarketPriceStoreService marketPriceStoreService) {
        this.dataGovClient = dataGovClient;
        this.marketPriceStoreService = marketPriceStoreService;
    }

    public SyncResult syncMarketPrices() {
        long startedAt = System.currentTimeMillis();
        long failedRecords = 0;

        try {
            List<DataGovRecordDto> records = dataGovClient.fetchAllRecords();
            List<MarketPrice> prices = new ArrayList<>(records.size());

            for (DataGovRecordDto record : records) {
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
