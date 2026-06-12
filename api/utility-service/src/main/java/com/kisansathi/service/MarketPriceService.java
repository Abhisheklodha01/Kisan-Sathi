package com.kisansathi.service;

import com.kisansathi.entity.MarketPrice;
import com.kisansathi.wrapper.market.request.MarketPriceLatestRequest;
import com.kisansathi.wrapper.market.request.MarketPriceSearchRequest;
import java.util.List;

public interface MarketPriceService {

    MarketPrice getMarketPriceById(Long id);

    List<MarketPrice> getMarketPricesByState(String state);

    List<MarketPrice> getMarketPricesByDistrict(String district);

    List<MarketPrice> getMarketPricesByDistrictAndMarket(String district, String marketName);

    List<MarketPrice> getMarketPricesByCommodity(String commodity);

    List<MarketPrice> searchMarketPrices(MarketPriceSearchRequest request);

    List<MarketPrice> getLatestMarketPrices(MarketPriceLatestRequest request);
}
