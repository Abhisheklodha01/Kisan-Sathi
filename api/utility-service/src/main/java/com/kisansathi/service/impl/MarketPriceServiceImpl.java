package com.kisansathi.service.impl;

import com.kisansathi.entity.MarketPrice;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.repository.MarketPriceRepository;
import com.kisansathi.service.MarketPriceService;
import com.kisansathi.wrapper.market.request.MarketPriceLatestRequest;
import com.kisansathi.wrapper.market.request.MarketPriceSearchRequest;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MarketPriceServiceImpl implements MarketPriceService {

    @Autowired
    private MarketPriceRepository marketPriceRepository;

    @Override
    public MarketPrice getMarketPriceById(Long id) {
        return marketPriceRepository.findById(id)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.MARKET_PRICE_NOT_FOUND));
    }

    @Override
    public List<MarketPrice> getMarketPricesByState(String state) {
        return requireNonEmpty(
                marketPriceRepository.findByStateIgnoreCaseOrderByPriceDateDescDistrictAscMarketNameAsc(state),
                ApiErrorCode.MARKET_PRICES_NOT_FOUND_BY_STATE);
    }

    @Override
    public List<MarketPrice> getMarketPricesByDistrict(String district) {
        return requireNonEmpty(
                marketPriceRepository.findByDistrictIgnoreCaseOrderByPriceDateDescMarketNameAscCommodityAsc(district),
                ApiErrorCode.MARKET_PRICES_NOT_FOUND_BY_DISTRICT);
    }

    @Override
    public List<MarketPrice> getMarketPricesByDistrictAndMarket(String district, String marketName) {
        return requireNonEmpty(
                marketPriceRepository.findByDistrictIgnoreCaseAndMarketNameIgnoreCaseOrderByPriceDateDescCommodityAsc(
                        district, marketName),
                ApiErrorCode.MARKET_PRICES_NOT_FOUND);
    }

    @Override
    public List<MarketPrice> getMarketPricesByCommodity(String commodity) {
        return requireNonEmpty(
                marketPriceRepository.findByCommodityIgnoreCaseOrderByPriceDateDescDistrictAscMarketNameAsc(commodity),
                ApiErrorCode.MARKET_PRICES_NOT_FOUND_BY_COMMODITY);
    }

    @Override
    public List<MarketPrice> searchMarketPrices(MarketPriceSearchRequest request) {
        if (!hasAnySearchField(request)) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, ApiErrorCode.INVALID_MARKET_PRICE_SEARCH);
        }

        return requireNonEmpty(
                marketPriceRepository.search(
                        blankToNull(request.getState()),
                        blankToNull(request.getDistrict()),
                        blankToNull(request.getMarketName()),
                        blankToNull(request.getCommodity()),
                        blankToNull(request.getVariety()),
                        request.getPriceDate(),
                        request.getStartDate(),
                        request.getEndDate()),
                ApiErrorCode.MARKET_PRICES_NOT_FOUND);
    }

    @Override
    public List<MarketPrice> getLatestMarketPrices(MarketPriceLatestRequest request) {
        if (!StringUtils.hasText(request.getState())
                && !StringUtils.hasText(request.getDistrict())
                && !StringUtils.hasText(request.getCommodity())) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, ApiErrorCode.INVALID_MARKET_PRICE_SEARCH);
        }

        LocalDate latestDate = marketPriceRepository.findLatestPriceDate(
                        blankToNull(request.getState()),
                        blankToNull(request.getDistrict()),
                        blankToNull(request.getCommodity()))
                .orElseThrow(() -> new ApiException(
                        ApiErrorCode.NOT_FOUND, ApiErrorCode.MARKET_PRICES_NOT_FOUND_LATEST));

        return requireNonEmpty(
                marketPriceRepository.search(
                        blankToNull(request.getState()),
                        blankToNull(request.getDistrict()),
                        null,
                        blankToNull(request.getCommodity()),
                        null,
                        latestDate,
                        null,
                        null),
                ApiErrorCode.MARKET_PRICES_NOT_FOUND_LATEST);
    }

    private boolean hasAnySearchField(MarketPriceSearchRequest request) {
        return StringUtils.hasText(request.getState())
                || StringUtils.hasText(request.getDistrict())
                || StringUtils.hasText(request.getMarketName())
                || StringUtils.hasText(request.getCommodity())
                || StringUtils.hasText(request.getVariety())
                || request.getPriceDate() != null
                || request.getStartDate() != null
                || request.getEndDate() != null;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }

    private List<MarketPrice> requireNonEmpty(List<MarketPrice> prices, String message) {
        if (prices.isEmpty()) {
            throw new ApiException(ApiErrorCode.NOT_FOUND, message);
        }
        return prices;
    }
}
