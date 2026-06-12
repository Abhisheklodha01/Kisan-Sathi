package com.kisansathi.wrapper.admin.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminFarmSummaryResponse {

    private Long id;
    private String farmName;
    private String villageName;
    private String district;
    private String state;
    private String areaAcres;
    private String ownerName;
}
