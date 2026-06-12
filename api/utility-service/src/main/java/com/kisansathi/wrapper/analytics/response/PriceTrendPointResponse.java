package com.kisansathi.wrapper.analytics.response;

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
public class PriceTrendPointResponse {

    private LocalDate date;
    private BigDecimal avgModalPrice;
}
