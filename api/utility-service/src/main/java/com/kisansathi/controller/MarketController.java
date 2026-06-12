package com.kisansathi.controller;

import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.MarketService;
import com.kisansathi.wrapper.market.request.MarketSearchRequest;
import com.kisansathi.wrapper.market.response.MarketResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/markets")
public class MarketController {

    private final MarketService marketService;

    public MarketController(MarketService marketService) {
        this.marketService = marketService;
    }

    @GetMapping("/{id}")
    public ResponseModel<MarketResponse> getById(@PathVariable Long id) {
        MarketResponse market = MarketResponse.from(marketService.getMarketById(id));
        return ResponseModel.success("Market fetched successfully", market);
    }

    @GetMapping("/search")
    public ResponseModel<List<MarketResponse>> search(@ModelAttribute MarketSearchRequest request) {
        List<MarketResponse> markets = marketService.searchMarkets(request).stream()
                .map(MarketResponse::from)
                .toList();
        return ResponseModel.success("Markets fetched successfully", markets);
    }

    @GetMapping("/by-state/{state}")
    public ResponseModel<List<MarketResponse>> getByState(@PathVariable String state) {
        List<MarketResponse> markets = marketService.getMarketsByState(state).stream()
                .map(MarketResponse::from)
                .toList();
        return ResponseModel.success("Markets fetched successfully", markets);
    }

    @GetMapping("/by-district/{district}")
    public ResponseModel<List<MarketResponse>> getByDistrict(@PathVariable String district) {
        List<MarketResponse> markets = marketService.getMarketsByDistrict(district).stream()
                .map(MarketResponse::from)
                .toList();
        return ResponseModel.success("Markets fetched successfully", markets);
    }

    @GetMapping("/by-name")
    public ResponseModel<MarketResponse> getByDistrictAndName(
            @RequestParam String district,
            @RequestParam String marketName) {
        MarketResponse market = MarketResponse.from(
                marketService.getMarketByDistrictAndName(district, marketName));
        return ResponseModel.success("Market fetched successfully", market);
    }
}
