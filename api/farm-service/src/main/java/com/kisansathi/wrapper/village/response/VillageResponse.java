package com.kisansathi.wrapper.village.response;

import com.kisansathi.entity.VillageMaster;
import com.kisansathi.entity.VillageSoilType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VillageResponse {

    private Long id;
    private String villageName;
    private String taluka;
    private String district;
    private String state;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private List<String> typicalSoilTypes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static VillageResponse from(VillageMaster village) {
        return VillageResponse.builder()
                .id(village.getId())
                .villageName(village.getVillageName())
                .taluka(village.getTaluka())
                .district(village.getDistrict())
                .state(village.getState())
                .latitude(village.getLatitude())
                .longitude(village.getLongitude())
                .typicalSoilTypes(village.getTypicalSoilTypes().stream()
                        .map(VillageSoilType::getSoilType)
                        .toList())
                .createdAt(village.getCreatedAt())
                .updatedAt(village.getUpdatedAt())
                .build();
    }
}
