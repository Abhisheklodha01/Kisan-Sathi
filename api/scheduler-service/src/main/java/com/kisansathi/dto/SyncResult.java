package com.kisansathi.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SyncResult {

    long totalRecordsFetched;
    long insertedRecords;
    long uniqueRecords;
    long failedRecords;
    long executionTimeMs;
}
