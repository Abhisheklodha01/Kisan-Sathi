package com.kisansathi.wrapper.farmcrop.response;

import com.kisansathi.entity.FarmCrop;
import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmCropResponse {

    private Long id;
    private Long farmId;
    private String cropName;
    private Season season;
    private String sowingMonth;
    private WaterSource waterSource;
    private boolean isCurrent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FarmCropResponse from(FarmCrop crop) {
        return FarmCropResponse.builder()
                .id(crop.getId())
                .farmId(crop.getFarmId())
                .cropName(crop.getCropName())
                .season(crop.getSeason())
                .sowingMonth(crop.getSowingMonth())
                .waterSource(crop.getWaterSource())
                .isCurrent(crop.isCurrent())
                .createdAt(crop.getCreatedAt())
                .updatedAt(crop.getUpdatedAt())
                .build();
    }
}
