package com.kisansathi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DataGovRecordDto {

    private String state;
    private String district;
    private String market;
    private String commodity;
    private String variety;
    private String grade;

    @JsonProperty("arrival_date")
    private String arrivalDate;

    @JsonProperty("min_price")
    private Object minPrice;

    @JsonProperty("max_price")
    private Object maxPrice;

    @JsonProperty("modal_price")
    private Object modalPrice;
}
