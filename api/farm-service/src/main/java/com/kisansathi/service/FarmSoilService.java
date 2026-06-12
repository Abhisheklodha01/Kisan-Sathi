package com.kisansathi.service;

import com.kisansathi.entity.FarmSoil;
import com.kisansathi.wrapper.farmsoil.request.FarmSoilFilterRequest;
import java.util.List;

public interface FarmSoilService {

    FarmSoil createFarmSoil(FarmSoil farmSoil);

    FarmSoil getFarmSoilById(Long id);

    FarmSoil getFarmSoilByFarmId(Long farmId);

    List<FarmSoil> searchFarmSoil(FarmSoilFilterRequest filter, List<String> rawFilters);

    FarmSoil updateFarmSoil(FarmSoil farmSoil);

    void deleteFarmSoil(Long id);
}
