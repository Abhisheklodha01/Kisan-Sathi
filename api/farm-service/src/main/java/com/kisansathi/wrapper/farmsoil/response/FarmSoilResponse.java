package com.kisansathi.wrapper.farmsoil.response;

import com.kisansathi.entity.FarmSoil;
import com.kisansathi.enums.SoilColor;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmSoilResponse {

    private Long id;
    private Long farmId;
    private SoilColor soilColor;
    private String soilTypeDerived;
    private boolean getsWaterlogged;
    private String lastFertilizerUsed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FarmSoilResponse from(FarmSoil soil) {
        return FarmSoilResponse.builder()
                .id(soil.getId())
                .farmId(soil.getFarmId())
                .soilColor(soil.getSoilColor())
                .soilTypeDerived(soil.getSoilTypeDerived())
                .getsWaterlogged(soil.isGetsWaterlogged())
                .lastFertilizerUsed(soil.getLastFertilizerUsed())
                .createdAt(soil.getCreatedAt())
                .updatedAt(soil.getUpdatedAt())
                .build();
    }
}
