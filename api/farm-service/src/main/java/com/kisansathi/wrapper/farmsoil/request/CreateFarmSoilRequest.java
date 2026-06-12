package com.kisansathi.wrapper.farmsoil.request;

import com.kisansathi.enums.SoilColor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateFarmSoilRequest {

    @NotNull(message = "Farm ID is required")
    private Long farmId;

    @NotNull(message = "Soil color is required")
    private SoilColor soilColor;

    private boolean getsWaterlogged;

    @Size(max = 200, message = "Last fertilizer used must be at most 200 characters")
    private String lastFertilizerUsed;
}
