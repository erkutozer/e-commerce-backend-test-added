package com.erkutozer.exception;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(RecordNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(RecordNotFoundException ex, HttpServletRequest request){
        return buildError(HttpStatus.NOT_FOUND, request, ex.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiError> handleInsufficient(InsufficientStockException ex, HttpServletRequest request){
        return buildError(HttpStatus.CONFLICT, request, ex.getMessage());
    }

    @ExceptionHandler(DuplicateRecordException.class)
    public ResponseEntity<ApiError> handleDublicate(DuplicateRecordException ex, HttpServletRequest request){
        return buildError(HttpStatus.CONFLICT, request, ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiError> handleCredentials(InvalidCredentialsException ex, HttpServletRequest request){
        return buildError(HttpStatus.UNAUTHORIZED, request, ex.getMessage());
    }


    private ResponseEntity<ApiError> buildError(HttpStatus status, HttpServletRequest request, String message){
        return ResponseEntity.status(status.value()).body(ApiError.of(status,request.getRequestURI(),message));
    }

}
