package com.kisansathi.service;

import com.kisansathi.config.DataGovProperties;
import com.kisansathi.entity.MarketPrice;
import com.kisansathi.repository.MarketPriceRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MarketPriceStoreService {

    private final MarketPriceRepository marketPriceRepository;
    private final DataGovProperties properties;

    public MarketPriceStoreService(
            MarketPriceRepository marketPriceRepository,
            DataGovProperties properties) {
        this.marketPriceRepository = marketPriceRepository;
        this.properties = properties;
    }

    @Transactional
    public void deleteAll() {
        marketPriceRepository.deleteAllPrices();
        marketPriceRepository.flush();
    }

    @Transactional
    public long saveBatch(List<MarketPrice> prices) {
        if (prices.isEmpty()) {
            return 0;
        }

        int batchSize = properties.getBatchSize();
        long inserted = 0;
        for (int index = 0; index < prices.size(); index += batchSize) {
            int end = Math.min(index + batchSize, prices.size());
            marketPriceRepository.saveAll(prices.subList(index, end));
            inserted += end - index;
        }
        return inserted;
    }

    @Transactional
    public long replaceAll(List<MarketPrice> prices) {
        deleteAll();
        return saveBatch(prices);
    }
}
