package com.kisansathi.service;

import com.kisansathi.entity.Farm;
import com.kisansathi.wrapper.farm.request.FarmFilterRequest;
import java.util.List;

public interface FarmService {

    Farm createFarm(Farm farm);

    Farm getFarmById(Long id);

    List<Farm> getFarmsByUserId(Long userId);

    List<Farm> getAllFarms();

    List<Farm> searchFarms(FarmFilterRequest filter, List<String> rawFilters);

    Farm updateFarm(Farm farm);

    void deleteFarm(Long id);
}
