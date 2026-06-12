package com.kisansathi.wrapper.farmcrop.request;

import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateFarmCropRequest {

    @Size(max = 100, message = "Crop name must be at most 100 characters")
    private String cropName;

    private Season season;

    @Size(max = 30, message = "Sowing month must be at most 30 characters")
    private String sowingMonth;

    private WaterSource waterSource;
}
