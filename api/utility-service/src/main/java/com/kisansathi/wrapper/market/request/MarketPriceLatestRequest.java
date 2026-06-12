package com.kisansathi.wrapper.market.request;

import lombok.Data;

@Data
public class MarketPriceLatestRequest {

    private String state;
    private String district;
    private String commodity;
}
