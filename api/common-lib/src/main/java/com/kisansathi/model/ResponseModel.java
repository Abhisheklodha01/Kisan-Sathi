package com.kisansathi.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseModel<T> {

    private int code;
    private String message;
    private T data;

    public static <T> ResponseModel<T> of(int code, String message, T data) {
        return ResponseModel.<T>builder()
                .code(code)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ResponseModel<T> success(String message, T data) {
        return of(200, message, data);
    }

    public static <T> ResponseModel<T> created(String message, T data) {
        return of(201, message, data);
    }

    public static ResponseModel<Void> deleted(String message) {
        return of(200, message, null);
    }

    public static <T> ResponseModel<T> error(int code, String message) {
        return of(code, message, null);
    }
}
