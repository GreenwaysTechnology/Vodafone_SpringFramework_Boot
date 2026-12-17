package com.vodafone.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

// JSON body returned for every error handled by GlobalExceptionHandler
@JsonInclude(JsonInclude.Include.NON_NULL)   // "errors" is left out when there are no field errors
@Schema(description = "Error returned when a request fails")
public class ErrorResponse {

    @Schema(description = "When the error happened", example = "2026-12-17T11:02:03.233")
    private LocalDateTime timestamp;
    @Schema(description = "HTTP status code", example = "404")
    private int status;
    @Schema(description = "HTTP status text", example = "Not Found")
    private String error;
    @Schema(description = "What went wrong", example = "Product not found with id: 999")
    private String message;
    @Schema(description = "Request path", example = "/api/products/999")
    private String path;
    @Schema(description = "Validation errors by field (only for validation failures)",
            example = "{\"name\": \"Product name is required\"}")
    private Map<String, String> errors;      // field name -> validation message

    public ErrorResponse(int status, String error, String message, String path) {
        this(status, error, message, path, null);
    }

    public ErrorResponse(int status, String error, String message, String path, Map<String, String> errors) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.errors = errors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
