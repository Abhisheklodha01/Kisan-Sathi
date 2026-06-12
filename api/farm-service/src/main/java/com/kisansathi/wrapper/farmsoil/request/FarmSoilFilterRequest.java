package com.kisansathi.wrapper.farmsoil.request;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.enums.SoilColor;
import lombok.Data;

@Data
public class FarmSoilFilterRequest {

    private Long farmId;
    private FilterOperator farmIdOp;

    private SoilColor soilColor;
    private FilterOperator soilColorOp;

    private String soilTypeDerived;
    private FilterOperator soilTypeDerivedOp;

    private Boolean getsWaterlogged;
    private FilterOperator getsWaterloggedOp;

    private String lastFertilizerUsed;
    private FilterOperator lastFertilizerUsedOp;
}
