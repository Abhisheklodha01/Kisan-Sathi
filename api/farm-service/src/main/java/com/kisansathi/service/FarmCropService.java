package com.kisansathi.service;

import com.kisansathi.entity.FarmCrop;
import com.kisansathi.wrapper.farmcrop.request.FarmCropFilterRequest;
import java.util.List;

public interface FarmCropService {

    FarmCrop createFarmCrop(FarmCrop farmCrop);

    FarmCrop getFarmCropById(Long id);

    List<FarmCrop> getFarmCropsByFarmId(Long farmId);

    FarmCrop getCurrentFarmCropByFarmId(Long farmId);

    List<FarmCrop> searchFarmCrops(FarmCropFilterRequest filter, List<String> rawFilters);

    FarmCrop updateFarmCrop(FarmCrop farmCrop);

    void deleteFarmCrop(Long id);
}
