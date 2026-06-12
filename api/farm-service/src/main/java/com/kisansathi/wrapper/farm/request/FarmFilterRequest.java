package com.kisansathi.wrapper.farm.request;

import com.kisansathi.enums.FilterOperator;
import lombok.Data;

@Data
public class FarmFilterRequest {

    private Long userId;
    private FilterOperator userIdOp;

    private String farmName;
    private FilterOperator farmNameOp;

    private String villageName;
    private FilterOperator villageNameOp;

    private String taluka;
    private FilterOperator talukaOp;

    private String district;
    private FilterOperator districtOp;

    private String state;
    private FilterOperator stateOp;

    private String areaAcres;
    private FilterOperator areaAcresOp;

    private String preferredLanguage;
    private FilterOperator preferredLanguageOp;
}
