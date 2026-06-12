package com.kisansathi.wrapper.response;

import com.kisansathi.dto.SyncResult;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncJobResponse {

    private String job;
    private String status;
    private Long totalRecordsFetched;
    private Long uniqueRecords;
    private Long insertedRecords;
    private Long failedRecords;
    private Long executionTimeMs;

    public static SyncJobResponse fromSyncResult(String job, SyncResult result) {
        return SyncJobResponse.builder()
                .job(job)
                .status("completed")
                .totalRecordsFetched(result.getTotalRecordsFetched())
                .uniqueRecords(result.getUniqueRecords())
                .insertedRecords(result.getInsertedRecords())
                .failedRecords(result.getFailedRecords())
                .executionTimeMs(result.getExecutionTimeMs())
                .build();
    }

    public static SyncJobResponse completed(String job) {
        return SyncJobResponse.builder()
                .job(job)
                .status("completed")
                .build();
    }

    public static SyncJobResponse started(String job) {
        return SyncJobResponse.builder()
                .job(job)
                .status("started")
                .build();
    }
}
