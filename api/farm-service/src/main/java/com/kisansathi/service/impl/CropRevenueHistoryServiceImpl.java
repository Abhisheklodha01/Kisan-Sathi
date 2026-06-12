package com.kisansathi.service.impl;

import com.kisansathi.entity.CropRevenueHistory;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.filter.FilterParser;
import com.kisansathi.filter.croprevenue.CropRevenueHistoryFilterRegistry;
import com.kisansathi.mapper.CropRevenueHistoryMapper;
import com.kisansathi.repository.CropRevenueHistoryRepository;
import com.kisansathi.service.CropRevenueHistoryService;
import com.kisansathi.service.FilterSearchService;
import com.kisansathi.wrapper.common.FieldFilter;
import com.kisansathi.wrapper.croprevenue.request.CreateCropRevenueHistoryRequest;
import com.kisansathi.wrapper.croprevenue.request.CropRevenueHistoryFilterRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CropRevenueHistoryServiceImpl implements CropRevenueHistoryService {

    @Autowired
    private CropRevenueHistoryRepository cropRevenueHistoryRepository;

    @Autowired
    private FilterSearchService filterSearchService;

    @Override
    public CropRevenueHistory createCropRevenueHistory(CreateCropRevenueHistoryRequest request) {
        return cropRevenueHistoryRepository.save(CropRevenueHistoryMapper.toEntity(request));
    }

    @Override
    public CropRevenueHistory getCropRevenueHistoryById(Long id) {
        return cropRevenueHistoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        ApiErrorCode.NOT_FOUND, ApiErrorCode.CROP_REVENUE_HISTORY_NOT_FOUND));
    }

    @Override
    public List<CropRevenueHistory> getCropRevenueHistoryByFarmId(Long farmId) {
        return cropRevenueHistoryRepository.findAllByFarmIdOrderByCreatedAtDesc(farmId);
    }

    @Override
    public List<CropRevenueHistory> searchCropRevenueHistory(
            CropRevenueHistoryFilterRequest filter,
            List<String> rawFilters) {
        List<FieldFilter> filters = FilterParser.parse(
                filter, rawFilters, CropRevenueHistoryFilterRegistry.INSTANCE);
        return filterSearchService.search(
                cropRevenueHistoryRepository, filters, CropRevenueHistoryFilterRegistry.INSTANCE);
    }

    @Override
    public List<CropRevenueHistory> searchCropRevenueHistory(List<FieldFilter> filters) {
        return filterSearchService.search(
                cropRevenueHistoryRepository, filters, CropRevenueHistoryFilterRegistry.INSTANCE);
    }

    @Override
    public void deleteCropRevenueHistory(Long id) {
        if (!cropRevenueHistoryRepository.existsById(id)) {
            throw new ApiException(
                    ApiErrorCode.NOT_FOUND, ApiErrorCode.CROP_REVENUE_HISTORY_NOT_FOUND);
        }
        cropRevenueHistoryRepository.deleteById(id);
    }
}
