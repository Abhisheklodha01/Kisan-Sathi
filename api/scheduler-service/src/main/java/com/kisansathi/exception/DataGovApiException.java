package com.kisansathi.exception;

public class DataGovApiException extends RuntimeException {

    public DataGovApiException(String message) {
        super(message);
    }

    public DataGovApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
