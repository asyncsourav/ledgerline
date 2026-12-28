package com.asyncsourav.ledgerline.common;

import java.time.Instant;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path,
        String correlationId
) {

    public ErrorResponse(
            Instant timestamp,
            int status,
            String code,
            String message,
            String path,
            String correlationId
    ) {
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp cannot be null");
        }
        if (status < 100 || status > 599) {
            throw new IllegalArgumentException("status must be a valid HTTP status code");
        }
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code cannot be null or empty");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message cannot be null or empty");
        }

        this.timestamp = timestamp;
        this.status = status;
        this.code = code;
        this.message = message;
        this.path = path;
        this.correlationId = correlationId;
    }

    public static ErrorResponse of(
            int status,
            String code,
            String message,
            String path,
            String correlationId
    ) {
        return new ErrorResponse(Instant.now(), status, code, message, path, correlationId);
    }
}
