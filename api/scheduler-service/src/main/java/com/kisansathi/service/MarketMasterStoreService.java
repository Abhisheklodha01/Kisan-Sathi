package com.kisansathi.service;

import com.kisansathi.config.DataGovProperties;
import com.kisansathi.entity.MarketMaster;
import com.kisansathi.repository.MarketMasterRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MarketMasterStoreService {

    private final MarketMasterRepository marketMasterRepository;
    private final DataGovProperties properties;

    public MarketMasterStoreService(
            MarketMasterRepository marketMasterRepository,
            DataGovProperties properties) {
        this.marketMasterRepository = marketMasterRepository;
        this.properties = properties;
    }

    @Transactional
    public void deleteAll() {
        marketMasterRepository.deleteAllMarkets();
        marketMasterRepository.flush();
    }

    @Transactional
    public long saveBatch(List<MarketMaster> markets) {
        if (markets.isEmpty()) {
            return 0;
        }

        int batchSize = properties.getBatchSize();
        for (int index = 0; index < markets.size(); index += batchSize) {
            int end = Math.min(index + batchSize, markets.size());
            marketMasterRepository.saveAll(markets.subList(index, end));
        }

        return markets.size();
    }
}
