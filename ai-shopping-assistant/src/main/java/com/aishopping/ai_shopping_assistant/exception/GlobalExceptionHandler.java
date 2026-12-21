
        package com.aishopping.ai_shopping_assistant.exception;

import com.aishopping.ai_shopping_assistant.dto.ErrorResponse;
import com.aishopping.ai_shopping_assistant.dto.ValidationErrorResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // HANDLE VALIDATION ERRORS
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationException(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        ValidationErrorResponse errorResponse =
                new ValidationErrorResponse(
                        "Validation failed",
                        errors,
                        HttpStatus.BAD_REQUEST.value()
                );

        return ResponseEntity
                .badRequest()
                .body(errorResponse);
    }

    // HANDLE RESPONSE STATUS EXCEPTIONS
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(
            ResponseStatusException exception) {

        ErrorResponse errorResponse = new ErrorResponse(
                exception.getReason() != null
                        ? exception.getReason()
                        : "Request failed",
                exception.getStatusCode().value()
        );

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(errorResponse);
    }

    // HANDLE OTHER UNEXPECTED EXCEPTIONS
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception exception) {

        // Log the actual exception for debugging
        exception.printStackTrace();

        ErrorResponse errorResponse = new ErrorResponse(
                "Something went wrong. Please try again later.",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }
}
