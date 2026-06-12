package com.kisansathi.service;

import com.kisansathi.entity.MarketMaster;
import com.kisansathi.wrapper.market.request.MarketSearchRequest;
import java.util.List;

public interface MarketService {

    MarketMaster getMarketById(Long id);

    MarketMaster getMarketByDistrictAndName(String district, String marketName);

    List<MarketMaster> getMarketsByState(String state);

    List<MarketMaster> getMarketsByDistrict(String district);

    List<MarketMaster> searchMarkets(MarketSearchRequest request);
}
