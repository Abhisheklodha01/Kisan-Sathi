package com.kisansathi.wrapper.analytics.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopCropResponse {

    private String commodity;
    private BigDecimal avgModalPrice;
    private long recordCount;
    private List<PriceTrendPointResponse> trend;
}
