package com.movieticketbooking.exception;

import lombok.Getter;

import java.time.Instant;
import java.util.Map;

@Getter
public class ApiErrorResponse {

    private final Instant timestamp = Instant.now();
    private final String error;
    private final String message;
    private final Map<String, String> fieldErrors;

    public ApiErrorResponse(String error, String message) {
        this(error, message, null);
    }

    public ApiErrorResponse(String error, String message, Map<String, String> fieldErrors) {
        this.error = error;
        this.message = message;
        this.fieldErrors = fieldErrors;
    }
}
