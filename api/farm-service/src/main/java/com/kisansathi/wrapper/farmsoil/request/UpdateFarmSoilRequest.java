package com.kisansathi.wrapper.farmsoil.request;

import com.kisansathi.enums.SoilColor;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateFarmSoilRequest {

    private SoilColor soilColor;

    private Boolean getsWaterlogged;

    @Size(max = 200, message = "Last fertilizer used must be at most 200 characters")
    private String lastFertilizerUsed;
}
