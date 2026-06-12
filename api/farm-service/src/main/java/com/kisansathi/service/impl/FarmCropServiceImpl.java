package com.kisansathi.service.impl;

import com.kisansathi.entity.FarmCrop;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.filter.FilterParser;
import com.kisansathi.filter.farmcrop.FarmCropFilterRegistry;
import com.kisansathi.repository.FarmCropRepository;
import com.kisansathi.repository.FarmRepository;
import com.kisansathi.service.FarmCropService;
import com.kisansathi.service.FilterSearchService;
import com.kisansathi.wrapper.common.FieldFilter;
import com.kisansathi.wrapper.farmcrop.request.FarmCropFilterRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FarmCropServiceImpl implements FarmCropService {

    @Autowired
    private FarmCropRepository farmCropRepository;

    @Autowired
    private FarmRepository farmRepository;

    @Autowired
    private FilterSearchService filterSearchService;

    @Override
    @Transactional
    public FarmCrop createFarmCrop(FarmCrop farmCrop) {
        ensureFarmExists(farmCrop.getFarmId());
        farmCropRepository.clearCurrentByFarmId(farmCrop.getFarmId());
        farmCrop.setCurrent(true);
        return farmCropRepository.save(farmCrop);
    }

    @Override
    public FarmCrop getFarmCropById(Long id) {
        return farmCropRepository.findById(id)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_CROP_NOT_FOUND));
    }

    @Override
    public List<FarmCrop> getFarmCropsByFarmId(Long farmId) {
        ensureFarmExists(farmId);
        return farmCropRepository.findAllByFarmIdOrderByCreatedAtDesc(farmId);
    }

    @Override
    public FarmCrop getCurrentFarmCropByFarmId(Long farmId) {
        ensureFarmExists(farmId);
        return farmCropRepository.findByFarmIdAndIsCurrentTrue(farmId)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_CROP_NOT_FOUND));
    }

    @Override
    public List<FarmCrop> searchFarmCrops(FarmCropFilterRequest filter, List<String> rawFilters) {
        List<FieldFilter> filters = FilterParser.parse(filter, rawFilters, FarmCropFilterRegistry.INSTANCE);
        return filterSearchService.search(farmCropRepository, filters, FarmCropFilterRegistry.INSTANCE);
    }

    @Override
    public FarmCrop updateFarmCrop(FarmCrop farmCrop) {
        farmCropRepository.findById(farmCrop.getId())
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_CROP_NOT_FOUND));
        return farmCropRepository.save(farmCrop);
    }

    @Override
    @Transactional
    public void deleteFarmCrop(Long id) {
        FarmCrop crop = farmCropRepository.findById(id)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_CROP_NOT_FOUND));

        Long farmId = crop.getFarmId();
        boolean wasCurrent = crop.isCurrent();
        farmCropRepository.delete(crop);

        if (wasCurrent) {
            farmCropRepository.findAllByFarmIdOrderByCreatedAtDesc(farmId).stream()
                    .findFirst()
                    .ifPresent(latest -> {
                        latest.setCurrent(true);
                        farmCropRepository.save(latest);
                    });
        }
    }

    private void ensureFarmExists(Long farmId) {
        if (!farmRepository.existsById(farmId)) {
            throw new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_NOT_FOUND);
        }
    }
}
