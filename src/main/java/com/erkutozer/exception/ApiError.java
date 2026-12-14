package com.erkutozer.exception;

import org.springframework.http.HttpStatus;

import java.time.Instant;

public record ApiError(
        Instant timeStamp,
        String path,
        String error,
        int status,
        String message

) {
    public static ApiError of(HttpStatus status, String path, String message){
        return new ApiError(
                Instant.now(),
                path,
                status.getReasonPhrase(),
                status.value(),
                message
                );
    }
}
