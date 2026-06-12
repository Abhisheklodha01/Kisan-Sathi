package com.kisansathi.wrapper.market.response;

import com.kisansathi.entity.MarketPrice;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketPriceResponse {

    private Long id;
    private String state;
    private String district;
    private String marketName;
    private String marketType;
    private String commodity;
    private String variety;
    private String grade;
    private BigDecimal minPrice;
    private BigDecimal modalPrice;
    private BigDecimal maxPrice;
    private LocalDate priceDate;
    private String source;
    private LocalDateTime fetchedAt;

    public static MarketPriceResponse from(MarketPrice price) {
        return MarketPriceResponse.builder()
                .id(price.getId())
                .state(price.getState())
                .district(price.getDistrict())
                .marketName(price.getMarketName())
                .marketType(price.getMarketType())
                .commodity(price.getCommodity())
                .variety(price.getVariety())
                .grade(price.getGrade())
                .minPrice(price.getMinPrice())
                .modalPrice(price.getModalPrice())
                .maxPrice(price.getMaxPrice())
                .priceDate(price.getPriceDate())
                .source(price.getSource())
                .fetchedAt(price.getUpdatedAt())
                .build();
    }
}
