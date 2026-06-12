package com.kisansathi.wrapper.farmcrop.request;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;
import lombok.Data;

@Data
public class FarmCropFilterRequest {

    private Long farmId;
    private FilterOperator farmIdOp;

    private String cropName;
    private FilterOperator cropNameOp;

    private Season season;
    private FilterOperator seasonOp;

    private String sowingMonth;
    private FilterOperator sowingMonthOp;

    private WaterSource waterSource;
    private FilterOperator waterSourceOp;

    private Boolean isCurrent;
    private FilterOperator isCurrentOp;
}
