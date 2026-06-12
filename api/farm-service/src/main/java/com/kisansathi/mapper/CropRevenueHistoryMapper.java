package com.kisansathi.mapper;

import com.kisansathi.entity.CropRevenueHistory;
import com.kisansathi.wrapper.croprevenue.request.CreateCropRevenueHistoryRequest;

public final class CropRevenueHistoryMapper {
    
    private CropRevenueHistoryMapper() {
    }

    public static CropRevenueHistory toEntity(CreateCropRevenueHistoryRequest request) {
        CropRevenueHistory cropRevenueHistory = new CropRevenueHistory();
        cropRevenueHistory.setFarmId(request.getFarmId());
        cropRevenueHistory.setCropName(request.getCropName());
        cropRevenueHistory.setSeason(request.getSeason());
        cropRevenueHistory.setWaterSource(request.getWaterSource());
        cropRevenueHistory.setSowingMonth(request.getSowingMonth());
        cropRevenueHistory.setHarvestMonth(request.getHarvestMonth());
        cropRevenueHistory.setQuantity(request.getQuantity());
        cropRevenueHistory.setPricePerUnit(request.getPricePerUnit());
        cropRevenueHistory.setRevenue(request.getRevenue());
        cropRevenueHistory.setAreaAcres(request.getAreaAcres());
        return cropRevenueHistory;
    }   
}
