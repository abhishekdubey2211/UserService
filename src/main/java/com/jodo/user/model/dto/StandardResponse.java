package com.jodo.user.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.jodo.user.exceptions.ErrorDetail;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) // ⬅️ Ignore null fields
public class StandardResponse<T> {

    private int status;                  // HTTP status code
    private String message;              // Success / Error message
    private List<T> data;                // Response payload
    private ErrorDetail errors;          // Field-level errors (optional)
    private String path;                 // Request path

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSS")
    private LocalDateTime timestamp;

    // -------------------------
    // Constructors
    // -------------------------

    public StandardResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public StandardResponse(int status, String message, List<T> data) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public StandardResponse(int status, String message, ErrorDetail errors, String path) {
        this.status = status;
        this.message = message;
        this.errors = errors;
        this.path = path;
        this.timestamp = LocalDateTime.now();
    }
}
