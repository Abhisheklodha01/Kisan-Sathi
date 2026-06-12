package com.kisansathi.wrapper.admin.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminMarketPriceSummaryResponse {

    private Long id;
    private String state;
    private String district;
    private String marketName;
    private String commodity;
    private String variety;
    private BigDecimal modalPrice;
    private LocalDate priceDate;
}
