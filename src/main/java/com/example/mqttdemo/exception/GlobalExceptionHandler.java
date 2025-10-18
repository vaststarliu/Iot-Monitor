package com.example.mqttdemo.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IdempotentException.class)
    public ResponseEntity<String> handleIdempotentException(IdempotentException e) {
        return ResponseEntity.status(409).body(e.getMessage());
    }
}