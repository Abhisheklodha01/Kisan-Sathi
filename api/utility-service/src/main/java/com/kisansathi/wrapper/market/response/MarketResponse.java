package com.kisansathi.wrapper.market.response;

import com.kisansathi.entity.MarketMaster;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketResponse {

    private Long id;
    private String state;
    private String district;
    private String marketName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MarketResponse from(MarketMaster market) {
        return MarketResponse.builder()
                .id(market.getId())
                .state(market.getState())
                .district(market.getDistrict())
                .marketName(market.getMarketName())
                .createdAt(market.getCreatedAt())
                .updatedAt(market.getUpdatedAt())
                .build();
    }
}
