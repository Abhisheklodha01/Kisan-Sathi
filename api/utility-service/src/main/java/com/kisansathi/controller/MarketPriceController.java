package com.kisansathi.controller;

import com.kisansathi.model.ResponseModel;
import com.kisansathi.service.MarketPriceService;
import com.kisansathi.wrapper.market.request.MarketPriceLatestRequest;
import com.kisansathi.wrapper.market.request.MarketPriceSearchRequest;
import com.kisansathi.wrapper.market.response.MarketPriceResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/market-prices")
public class MarketPriceController {

    private final MarketPriceService marketPriceService;

    public MarketPriceController(MarketPriceService marketPriceService) {
        this.marketPriceService = marketPriceService;
    }

    @GetMapping("/{id}")
    public ResponseModel<MarketPriceResponse> getById(@PathVariable Long id) {
        MarketPriceResponse price = MarketPriceResponse.from(marketPriceService.getMarketPriceById(id));
        return ResponseModel.success("Market price fetched successfully", price);
    }

    @GetMapping("/search")
    public ResponseModel<List<MarketPriceResponse>> search(@ModelAttribute MarketPriceSearchRequest request) {
        List<MarketPriceResponse> prices = marketPriceService.searchMarketPrices(request).stream()
                .map(MarketPriceResponse::from)
                .toList();
        return ResponseModel.success("Market prices fetched successfully", prices);
    }

    @GetMapping("/latest")
    public ResponseModel<List<MarketPriceResponse>> getLatest(@ModelAttribute MarketPriceLatestRequest request) {
        List<MarketPriceResponse> prices = marketPriceService.getLatestMarketPrices(request).stream()
                .map(MarketPriceResponse::from)
                .toList();
        return ResponseModel.success("Latest market prices fetched successfully", prices);
    }

    @GetMapping("/by-state/{state}")
    public ResponseModel<List<MarketPriceResponse>> getByState(@PathVariable String state) {
        List<MarketPriceResponse> prices = marketPriceService.getMarketPricesByState(state).stream()
                .map(MarketPriceResponse::from)
                .toList();
        return ResponseModel.success("Market prices fetched successfully", prices);
    }

    @GetMapping("/by-district/{district}")
    public ResponseModel<List<MarketPriceResponse>> getByDistrict(@PathVariable String district) {
        List<MarketPriceResponse> prices = marketPriceService.getMarketPricesByDistrict(district).stream()
                .map(MarketPriceResponse::from)
                .toList();
        return ResponseModel.success("Market prices fetched successfully", prices);
    }

    @GetMapping("/by-market")
    public ResponseModel<List<MarketPriceResponse>> getByMarket(
            @RequestParam String district,
            @RequestParam String marketName) {
        List<MarketPriceResponse> prices = marketPriceService
                .getMarketPricesByDistrictAndMarket(district, marketName).stream()
                .map(MarketPriceResponse::from)
                .toList();
        return ResponseModel.success("Market prices fetched successfully", prices);
    }

    @GetMapping("/by-commodity/{commodity}")
    public ResponseModel<List<MarketPriceResponse>> getByCommodity(@PathVariable String commodity) {
        List<MarketPriceResponse> prices = marketPriceService.getMarketPricesByCommodity(commodity).stream()
                .map(MarketPriceResponse::from)
                .toList();
        return ResponseModel.success("Market prices fetched successfully", prices);
    }
}
