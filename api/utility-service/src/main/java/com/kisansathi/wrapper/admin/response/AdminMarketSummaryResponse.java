package com.kisansathi.wrapper.admin.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminMarketSummaryResponse {

    private Long id;
    private String state;
    private String district;
    private String marketName;
}
