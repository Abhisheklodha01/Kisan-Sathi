package com.kisansathi.wrapper.village.request;

import com.kisansathi.enums.FilterOperator;
import lombok.Data;

@Data
public class VillageFilterRequest {

    private String villageName;
    private FilterOperator villageNameOp;

    private String taluka;
    private FilterOperator talukaOp;

    private String district;
    private FilterOperator districtOp;

    private String state;
    private FilterOperator stateOp;
}
