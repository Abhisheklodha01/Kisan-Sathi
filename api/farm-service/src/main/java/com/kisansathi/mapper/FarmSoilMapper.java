package com.kisansathi.mapper;

import com.kisansathi.enums.SoilColor;
import com.kisansathi.wrapper.farmsoil.request.CreateFarmSoilRequest;
import com.kisansathi.wrapper.farmsoil.request.UpdateFarmSoilRequest;
import com.kisansathi.entity.FarmSoil;

public final class FarmSoilMapper {

    private FarmSoilMapper() {
    }

    public static FarmSoil toEntity(CreateFarmSoilRequest request) {
        FarmSoil soil = new FarmSoil();
        soil.setFarmId(request.getFarmId());
        soil.setSoilColor(request.getSoilColor());
        soil.setSoilTypeDerived(deriveSoilType(request.getSoilColor()));
        soil.setGetsWaterlogged(request.isGetsWaterlogged());
        soil.setLastFertilizerUsed(request.getLastFertilizerUsed());
        return soil;
    }

    public static void applyUpdate(FarmSoil soil, UpdateFarmSoilRequest request) {
        if (request.getSoilColor() != null) {
            soil.setSoilColor(request.getSoilColor());
            soil.setSoilTypeDerived(deriveSoilType(request.getSoilColor()));
        }
        if (request.getGetsWaterlogged() != null) {
            soil.setGetsWaterlogged(request.getGetsWaterlogged());
        }
        if (request.getLastFertilizerUsed() != null) {
            soil.setLastFertilizerUsed(request.getLastFertilizerUsed());
        }
    }

    public static String deriveSoilType(SoilColor soilColor) {
        return switch (soilColor) {
            case BLACK -> "Black cotton";
            case RED -> "Laterite";
            case SANDY -> "Sandy loam";
            case MIXED -> "Mixed soil";
        };
    }
}
