package com.kisansathi.service;

import com.kisansathi.entity.CropRevenueHistory;
import com.kisansathi.wrapper.common.FieldFilter;
import com.kisansathi.wrapper.croprevenue.request.CreateCropRevenueHistoryRequest;
import com.kisansathi.wrapper.croprevenue.request.CropRevenueHistoryFilterRequest;

import java.util.List;

public interface CropRevenueHistoryService {

    CropRevenueHistory createCropRevenueHistory(CreateCropRevenueHistoryRequest request);

    CropRevenueHistory getCropRevenueHistoryById(Long id);

    List<CropRevenueHistory> getCropRevenueHistoryByFarmId(Long farmId);

    List<CropRevenueHistory> searchCropRevenueHistory(
            CropRevenueHistoryFilterRequest filter,
            List<String> rawFilters);

    List<CropRevenueHistory> searchCropRevenueHistory(List<FieldFilter> filters);

    void deleteCropRevenueHistory(Long id);
}
