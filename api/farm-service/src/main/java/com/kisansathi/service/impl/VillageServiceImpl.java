package com.kisansathi.service.impl;

import com.kisansathi.entity.VillageMaster;
import com.kisansathi.exception.ApiErrorCode;
import com.kisansathi.exception.ApiException;
import com.kisansathi.filter.FilterParser;
import com.kisansathi.filter.village.VillageFilterRegistry;
import com.kisansathi.repository.VillageMasterRepository;
import com.kisansathi.service.FilterSearchService;
import com.kisansathi.service.VillageService;
import com.kisansathi.wrapper.common.FieldFilter;
import com.kisansathi.wrapper.village.request.VillageFilterRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VillageServiceImpl implements VillageService {

    @Autowired
    private VillageMasterRepository villageMasterRepository;

    @Autowired
    private FilterSearchService filterSearchService;

    @Override
    @Transactional
    public VillageMaster createVillage(VillageMaster village) {
        if (villageMasterRepository.existsByVillageNameIgnoreCaseAndTalukaIgnoreCaseAndDistrictIgnoreCase(
                village.getVillageName(), village.getTaluka(), village.getDistrict())) {
            throw new ApiException(ApiErrorCode.CONFLICT, ApiErrorCode.VILLAGE_ALREADY_EXISTS);
        }
        return villageMasterRepository.save(village);
    }

    @Override
    @Transactional(readOnly = true)
    public VillageMaster getVillageById(Long id) {
        return villageMasterRepository.findWithSoilTypesById(id)
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.VILLAGE_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VillageMaster> getAllVillages() {
        return villageMasterRepository.findAllWithSoilTypesByOrderByVillageNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VillageMaster> searchVillages(VillageFilterRequest filter, List<String> rawFilters) {
        List<FieldFilter> filters = FilterParser.parse(filter, rawFilters, VillageFilterRegistry.INSTANCE);
        return filterSearchService.search(villageMasterRepository, filters, VillageFilterRegistry.INSTANCE);
    }

    @Override
    @Transactional
    public VillageMaster updateVillage(VillageMaster village) {
        villageMasterRepository.findWithSoilTypesById(village.getId())
                .orElseThrow(() -> new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.VILLAGE_NOT_FOUND));

        if (villageMasterRepository.existsByVillageNameIgnoreCaseAndTalukaIgnoreCaseAndDistrictIgnoreCaseAndIdNot(
                village.getVillageName(), village.getTaluka(), village.getDistrict(), village.getId())) {
            throw new ApiException(ApiErrorCode.CONFLICT, ApiErrorCode.VILLAGE_ALREADY_EXISTS);
        }
        return villageMasterRepository.save(village);
    }

    @Override
    public void deleteVillage(Long id) {
        if (!villageMasterRepository.existsById(id)) {
            throw new ApiException(ApiErrorCode.NOT_FOUND, ApiErrorCode.VILLAGE_NOT_FOUND);
        }
        villageMasterRepository.deleteById(id);
    }
}
