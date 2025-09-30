package com.lostandfound.network.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalStateException(IllegalStateException ex) {
        // Create a simple JSON response body with the error message.
        Map<String, String> errorResponse = Map.of("error", ex.getMessage());

        // Return the response with an HTTP 409 Conflict status.
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }
}