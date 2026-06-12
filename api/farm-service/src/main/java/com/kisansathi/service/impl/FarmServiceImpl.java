package com.kisansathi.service.impl;

import com.kisansathi.entity.Farm;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.filter.FilterParser;
import com.kisansathi.filter.farm.FarmFilterRegistry;
import com.kisansathi.repository.FarmRepository;
import com.kisansathi.service.FarmService;
import com.kisansathi.service.FilterSearchService;
import com.kisansathi.wrapper.common.FieldFilter;
import com.kisansathi.wrapper.farm.request.FarmFilterRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FarmServiceImpl implements FarmService {

    @Autowired
    private FarmRepository farmRepository;

    @Autowired
    private FilterSearchService filterSearchService;

    @Override
    public Farm createFarm(Farm farm) {
        if (farmRepository.existsByUserIdAndFarmNameIgnoreCase(farm.getUserId(), farm.getFarmName())) {
            throw new ApiException(ApiErrorCode.CONFLICT, ApiErrorCode.FARM_ALREADY_EXISTS);
        }
        return farmRepository.save(farm);
    }

    @Override
    public Farm getFarmById(Long id) {
        return farmRepository.findById(id)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_NOT_FOUND));
    }

    @Override
    public List<Farm> getFarmsByUserId(Long userId) {
        return farmRepository.findAllByUserId(userId);
    }

    @Override
    public List<Farm> getAllFarms() {
        return farmRepository.findAll();
    }

    @Override
    public List<Farm> searchFarms(FarmFilterRequest filter, List<String> rawFilters) {
        List<FieldFilter> filters = FilterParser.parse(filter, rawFilters, FarmFilterRegistry.INSTANCE);
        return filterSearchService.search(farmRepository, filters, FarmFilterRegistry.INSTANCE);
    }

    @Override
    public Farm updateFarm(Farm farm) {
        farmRepository.findById(farm.getId())
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_NOT_FOUND));

        if (farmRepository.existsByUserIdAndFarmNameIgnoreCaseAndIdNot(
                farm.getUserId(), farm.getFarmName(), farm.getId())) {
            throw new ApiException(ApiErrorCode.CONFLICT, ApiErrorCode.FARM_ALREADY_EXISTS);
        }
        return farmRepository.save(farm);
    }

    @Override
    public void deleteFarm(Long id) {
        if (!farmRepository.existsById(id)) {
            throw new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.FARM_NOT_FOUND);
        }
        farmRepository.deleteById(id);
    }
}
