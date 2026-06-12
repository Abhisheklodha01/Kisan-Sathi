package com.kisansathi.wrapper.market.request;

import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
public class MarketPriceSearchRequest {

    private String state;
    private String district;
    private String marketName;
    private String commodity;
    private String variety;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate priceDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
}
