package com.aishopping.ai_shopping_assistant.dto;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
public class ValidationErrorResponse {
    private final String message;
    private final Map<String, String> errors;
    private final int status;
    private final LocalDateTime timestamp;

    public ValidationErrorResponse(String message, Map<String,String> errors, int status) {
        this.message = message;
        this.errors = errors;
        this.status = status;
        this.timestamp = LocalDateTime.now();
    }

}
