package com.kisansathi.wrapper.market.request;

import lombok.Data;

@Data
public class MarketSearchRequest {

    private String state;
    private String district;
    private String marketName;
}
