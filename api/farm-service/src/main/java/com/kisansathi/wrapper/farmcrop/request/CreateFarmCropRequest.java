package com.kisansathi.wrapper.farmcrop.request;

import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateFarmCropRequest {

    @NotNull(message = "Farm ID is required")
    private Long farmId;

    @NotBlank(message = "Crop name is required")
    @Size(max = 100, message = "Crop name must be at most 100 characters")
    private String cropName;

    @NotNull(message = "Season is required")
    private Season season;

    @NotBlank(message = "Sowing month is required")
    @Size(max = 30, message = "Sowing month must be at most 30 characters")
    private String sowingMonth;

    @NotNull(message = "Water source is required")
    private WaterSource waterSource;
}
