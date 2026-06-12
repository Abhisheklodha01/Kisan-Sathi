package com.kisansathi.wrapper.admin.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminVillageSummaryResponse {

    private Long id;
    private String villageName;
    private String taluka;
    private String district;
    private String state;
}
