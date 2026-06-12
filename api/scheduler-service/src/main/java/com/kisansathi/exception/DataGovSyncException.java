package com.kisansathi.exception;

public class DataGovSyncException extends RuntimeException {

    public DataGovSyncException(String message) {
        super(message);
    }

    public DataGovSyncException(String message, Throwable cause) {
        super(message, cause);
    }
}
