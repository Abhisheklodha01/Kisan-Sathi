package com.kisansathi.mapper;

import com.kisansathi.entity.Farm;
import com.kisansathi.wrapper.farm.request.CreateFarmRequest;
import com.kisansathi.wrapper.farm.request.UpdateFarmRequest;

public final class FarmMapper {

    private FarmMapper() {
    }

    public static Farm toEntity(CreateFarmRequest request) {
        Farm farm = new Farm();
        farm.setUserId(request.getUserId());
        farm.setFarmName(request.getFarmName());
        farm.setVillageName(request.getVillageName());
        farm.setTaluka(request.getTaluka());
        farm.setDistrict(request.getDistrict());
        farm.setState(request.getState());
        farm.setLatitude(blankToNull(request.getLatitude()));
        farm.setLongitude(blankToNull(request.getLongitude()));
        farm.setAreaAcres(request.getAreaAcres());
        farm.setPreferredLanguage(request.getPreferredLanguage());
        return farm;
    }

    public static void applyUpdate(Farm farm, UpdateFarmRequest request) {
        if (request.getFarmName() != null) {
            farm.setFarmName(request.getFarmName());
        }
        if (request.getVillageName() != null) {
            farm.setVillageName(request.getVillageName());
        }
        if (request.getTaluka() != null) {
            farm.setTaluka(request.getTaluka());
        }
        if (request.getDistrict() != null) {
            farm.setDistrict(request.getDistrict());
        }
        if (request.getState() != null) {
            farm.setState(request.getState());
        }
        if (request.getLatitude() != null) {
            farm.setLatitude(blankToNull(request.getLatitude()));
        }
        if (request.getLongitude() != null) {
            farm.setLongitude(blankToNull(request.getLongitude()));
        }
        if (request.getAreaAcres() != null) {
            farm.setAreaAcres(request.getAreaAcres());
        }
        if (request.getPreferredLanguage() != null) {
            farm.setPreferredLanguage(request.getPreferredLanguage());
        }
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }
}
