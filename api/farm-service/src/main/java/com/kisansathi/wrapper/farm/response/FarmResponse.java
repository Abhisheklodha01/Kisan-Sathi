package com.kisansathi.wrapper.farm.response;

import com.kisansathi.entity.Farm;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmResponse {

    private Long id;
    private Long userId;
    private String farmName;
    private String villageName;
    private String taluka;
    private String district;
    private String state;
    private String latitude;
    private String longitude;
    private String areaAcres;
    private String preferredLanguage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FarmResponse from(Farm farm) {
        return FarmResponse.builder()
                .id(farm.getId())
                .userId(farm.getUserId())
                .farmName(farm.getFarmName())
                .villageName(farm.getVillageName())
                .taluka(farm.getTaluka())
                .district(farm.getDistrict())
                .state(farm.getState())
                .latitude(farm.getLatitude())
                .longitude(farm.getLongitude())
                .areaAcres(farm.getAreaAcres())
                .preferredLanguage(farm.getPreferredLanguage())
                .createdAt(farm.getCreatedAt())
                .updatedAt(farm.getUpdatedAt())
                .build();
    }
}
