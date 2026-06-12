package com.kisansathi.wrapper.croprevenue.response;

import java.time.LocalDateTime;

import com.kisansathi.entity.CropRevenueHistory;
import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CropRevenueHistoryResponse {

    private Long id;
    private Long farmId;
    private String cropName;
    private Season season;
    private WaterSource waterSource;
    private String sowingMonth;
    private String harvestMonth;
    private Double quantity;
    private Double pricePerUnit;
    private Double revenue;
    private String areaAcres;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CropRevenueHistoryResponse from(CropRevenueHistory cropRevenueHistory) {
        return CropRevenueHistoryResponse.builder()
                .id(cropRevenueHistory.getId())
                .farmId(cropRevenueHistory.getFarmId())
                .cropName(cropRevenueHistory.getCropName())
                .season(cropRevenueHistory.getSeason())
                .waterSource(cropRevenueHistory.getWaterSource())
                .sowingMonth(cropRevenueHistory.getSowingMonth())
                .harvestMonth(cropRevenueHistory.getHarvestMonth())
                .quantity(cropRevenueHistory.getQuantity())
                .pricePerUnit(cropRevenueHistory.getPricePerUnit())
                .revenue(cropRevenueHistory.getRevenue())
                .areaAcres(cropRevenueHistory.getAreaAcres())
                .createdAt(cropRevenueHistory.getCreatedAt())
                .updatedAt(cropRevenueHistory.getUpdatedAt())
                .build();
    }
}