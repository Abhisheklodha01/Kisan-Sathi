package com.kisansathi.service.impl;

import com.kisansathi.entity.FarmSoil;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.filter.FilterParser;
import com.kisansathi.filter.farmsoil.FarmSoilFilterRegistry;
import com.kisansathi.repository.FarmRepository;
import com.kisansathi.repository.FarmSoilRepository;
import com.kisansathi.service.FarmSoilService;
import com.kisansathi.service.FilterSearchService;
import com.kisansathi.wrapper.common.FieldFilter;
import com.kisansathi.wrapper.farmsoil.request.FarmSoilFilterRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FarmSoilServiceImpl implements FarmSoilService {

    @Autowired
    private FarmSoilRepository farmSoilRepository;

    @Autowired
    private FarmRepository farmRepository;

    @Autowired
    private FilterSearchService filterSearchService;

    @Override
    public FarmSoil createFarmSoil(FarmSoil farmSoil) {
        ensureFarmExists(farmSoil.getFarmId());
        if (farmSoilRepository.existsByFarmId(farmSoil.getFarmId())) {
            throw new ApiException(ApiErrorCode.CONFLICT, ApiErrorCode.FARM_SOIL_ALREADY_EXISTS);
        }
        return farmSoilRepository.save(farmSoil);
    }

    @Override
    public FarmSoil getFarmSoilById(Long id) {
        return farmSoilRepository.findById(id)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_SOIL_NOT_FOUND));
    }

    @Override
    public FarmSoil getFarmSoilByFarmId(Long farmId) {
        ensureFarmExists(farmId);
        return farmSoilRepository.findByFarmId(farmId)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_SOIL_NOT_FOUND));
    }

    @Override
    public List<FarmSoil> searchFarmSoil(FarmSoilFilterRequest filter, List<String> rawFilters) {
        List<FieldFilter> filters = FilterParser.parse(filter, rawFilters, FarmSoilFilterRegistry.INSTANCE);
        return filterSearchService.search(farmSoilRepository, filters, FarmSoilFilterRegistry.INSTANCE);
    }

    @Override
    public FarmSoil updateFarmSoil(FarmSoil farmSoil) {
        farmSoilRepository.findById(farmSoil.getId())
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_SOIL_NOT_FOUND));
        return farmSoilRepository.save(farmSoil);
    }

    @Override
    public void deleteFarmSoil(Long id) {
        if (!farmSoilRepository.existsById(id)) {
            throw new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_SOIL_NOT_FOUND);
        }
        farmSoilRepository.deleteById(id);
    }

    private void ensureFarmExists(Long farmId) {
        if (!farmRepository.existsById(farmId)) {
            throw new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_NOT_FOUND);
        }
    }
}
