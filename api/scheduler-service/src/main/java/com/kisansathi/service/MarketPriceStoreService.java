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
    public long replaceAll(List<MarketPrice> prices) {
        marketPriceRepository.deleteAllPrices();
        marketPriceRepository.flush();

        int batchSize = properties.getBatchSize();
        for (int index = 0; index < prices.size(); index += batchSize) {
            int end = Math.min(index + batchSize, prices.size());
            marketPriceRepository.saveAll(prices.subList(index, end));
        }

        return prices.size();
    }
}
