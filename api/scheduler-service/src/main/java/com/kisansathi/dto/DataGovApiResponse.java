package com.kisansathi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DataGovApiResponse {

    private Integer total;
    private Integer count;
    private Integer offset;
    private Integer limit;
    private String status;
    private List<DataGovRecordDto> records;

    @JsonProperty("index_name")
    private String indexName;
}
