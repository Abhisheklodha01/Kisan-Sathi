package com.kisansathi.wrapper.request;

import lombok.Data;

@Data
public class StopSyncRequest {

    /** Sync job id, e.g. weather, data-gov. Leave blank to stop all running jobs. */
    private String job;
}
