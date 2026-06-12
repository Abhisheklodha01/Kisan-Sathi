package com.kisansathi.exception;

import com.kisansathi.model.ResponseModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SchedulerExceptionHandler {

    @ExceptionHandler({DataGovApiException.class, DataGovSyncException.class})
    public ResponseEntity<ResponseModel<Void>> handleDataGovSyncException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseModel.error(500, ex.getMessage()));
    }
}
