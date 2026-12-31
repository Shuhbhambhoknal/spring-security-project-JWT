package com.photostudio.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDTO(LocalDateTime timestamp, int status, String error, String message, String path,
                               Map<String, String> validationErrors) {
    // Convenience constructor for standard errors without field-level validation maps
    public ErrorResponseDTO(LocalDateTime timestamp, int status, String error, String message, String path) {
        this(timestamp, status, error, message, path, null);
    }
}

