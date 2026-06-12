package com.kisansathi.mapper;

import com.kisansathi.entity.FarmCrop;
import com.kisansathi.wrapper.farmcrop.request.CreateFarmCropRequest;
import com.kisansathi.wrapper.farmcrop.request.UpdateFarmCropRequest;

public final class FarmCropMapper {

    private FarmCropMapper() {
    }

    public static FarmCrop toEntity(CreateFarmCropRequest request) {
        FarmCrop crop = new FarmCrop();
        crop.setFarmId(request.getFarmId());
        crop.setCropName(request.getCropName());
        crop.setSeason(request.getSeason());
        crop.setSowingMonth(request.getSowingMonth());
        crop.setWaterSource(request.getWaterSource());
        crop.setCurrent(true);
        return crop;
    }

    public static void applyUpdate(FarmCrop crop, UpdateFarmCropRequest request) {
        if (request.getCropName() != null) {
            crop.setCropName(request.getCropName());
        }
        if (request.getSeason() != null) {
            crop.setSeason(request.getSeason());
        }
        if (request.getSowingMonth() != null) {
            crop.setSowingMonth(request.getSowingMonth());
        }
        if (request.getWaterSource() != null) {
            crop.setWaterSource(request.getWaterSource());
        }
    }
}
