package com.kisansathi.wrapper.admin.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminCropRevenueSummaryResponse {

    private Long id;
    private Long farmId;
    private String farmName;
    private String cropName;
    private String season;
    private String harvestMonth;
    private Double revenue;
}
