package com.kisansathi.service.impl;

import com.kisansathi.entity.MarketMaster;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.repository.MarketMasterRepository;
import com.kisansathi.service.MarketService;
import com.kisansathi.wrapper.market.request.MarketSearchRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MarketServiceImpl implements MarketService {

    @Autowired
    private MarketMasterRepository marketMasterRepository;

    @Override
    public MarketMaster getMarketById(Long id) {
        return marketMasterRepository.findById(id)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.MARKET_NOT_FOUND));
    }

    @Override
    public MarketMaster getMarketByDistrictAndName(String district, String marketName) {
        return marketMasterRepository.findByDistrictIgnoreCaseAndMarketNameIgnoreCase(district, marketName)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.MARKET_NOT_FOUND));
    }

    @Override
    public List<MarketMaster> getMarketsByState(String state) {
        return requireNonEmpty(
                marketMasterRepository.findByStateIgnoreCaseOrderByDistrictAscMarketNameAsc(state),
                ApiErrorCode.MARKETS_NOT_FOUND_BY_STATE);
    }

    @Override
    public List<MarketMaster> getMarketsByDistrict(String district) {
        return requireNonEmpty(
                marketMasterRepository.findByDistrictIgnoreCaseOrderByMarketNameAsc(district),
                ApiErrorCode.MARKETS_NOT_FOUND_BY_DISTRICT);
    }

    @Override
    public List<MarketMaster> searchMarkets(MarketSearchRequest request) {
        if (!StringUtils.hasText(request.getState())
                && !StringUtils.hasText(request.getDistrict())
                && !StringUtils.hasText(request.getMarketName())) {
            throw new ApiException(ApiErrorCode.BAD_REQUEST, ApiErrorCode.INVALID_MARKET_SEARCH);
        }

        return requireNonEmpty(
                marketMasterRepository.search(
                        blankToNull(request.getState()),
                        blankToNull(request.getDistrict()),
                        blankToNull(request.getMarketName())),
                ApiErrorCode.MARKETS_NOT_FOUND);
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }

    private List<MarketMaster> requireNonEmpty(List<MarketMaster> markets, String message) {
        if (markets.isEmpty()) {
            throw new ApiException(ApiErrorCode.NOT_FOUND, message);
        }
        return markets;
    }
}
