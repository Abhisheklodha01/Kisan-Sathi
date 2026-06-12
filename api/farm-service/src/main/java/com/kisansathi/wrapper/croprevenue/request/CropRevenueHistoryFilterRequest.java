package com.kisansathi.wrapper.croprevenue.request;

import com.kisansathi.enums.FilterOperator;
import com.kisansathi.enums.Season;
import com.kisansathi.enums.WaterSource;
import lombok.Data;

@Data
public class CropRevenueHistoryFilterRequest {

    private Long farmId;
    private FilterOperator farmIdOp;

    private String cropName;
    private FilterOperator cropNameOp;

    private Season season;
    private FilterOperator seasonOp;

    private WaterSource waterSource;
    private FilterOperator waterSourceOp;

    private String sowingMonth;
    private FilterOperator sowingMonthOp;

    private String harvestMonth;
    private FilterOperator harvestMonthOp;

    private String areaAcres;
    private FilterOperator areaAcresOp;

    private Double quantity;
    private FilterOperator quantityOp;

    private Double pricePerUnit;
    private FilterOperator pricePerUnitOp;

    private Double revenue;
    private FilterOperator revenueOp;
}
