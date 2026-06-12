package com.kisansathi.mapper;

import com.kisansathi.entity.VillageMaster;
import com.kisansathi.entity.VillageSoilType;
import com.kisansathi.wrapper.village.request.CreateVillageRequest;
import com.kisansathi.wrapper.village.request.UpdateVillageRequest;

import java.util.ArrayList;
import java.util.List;

public final class VillageMapper {

    private VillageMapper() {
    }

    public static VillageMaster toEntity(CreateVillageRequest request) {
        VillageMaster village = new VillageMaster();
        village.setVillageName(request.getVillageName());
        village.setTaluka(request.getTaluka());
        village.setDistrict(request.getDistrict());
        village.setState(request.getState());
        village.setLatitude(request.getLatitude());
        village.setLongitude(request.getLongitude());
        village.setTypicalSoilTypes(toSoilTypeEntities(village, request.getTypicalSoilTypes()));
        return village;
    }

    public static void applyUpdate(VillageMaster village, UpdateVillageRequest request) {
        if (request.getVillageName() != null) {
            village.setVillageName(request.getVillageName());
        }
        if (request.getTaluka() != null) {
            village.setTaluka(request.getTaluka());
        }
        if (request.getDistrict() != null) {
            village.setDistrict(request.getDistrict());
        }
        if (request.getState() != null) {
            village.setState(request.getState());
        }
        if (request.getLatitude() != null) {
            village.setLatitude(request.getLatitude());
        }
        if (request.getLongitude() != null) {
            village.setLongitude(request.getLongitude());
        }
        if (request.getTypicalSoilTypes() != null) {
            village.getTypicalSoilTypes().clear();
            village.getTypicalSoilTypes().addAll(toSoilTypeEntities(village, request.getTypicalSoilTypes()));
        }
    }

    private static List<VillageSoilType> toSoilTypeEntities(VillageMaster village, List<String> soilTypes) {
        List<VillageSoilType> entities = new ArrayList<>();
        if (soilTypes == null) {
            return entities;
        }
        for (String soilType : soilTypes) {
            VillageSoilType entry = new VillageSoilType();
            entry.setVillage(village);
            entry.setSoilType(soilType);
            entities.add(entry);
        }
        return entities;
    }
}
