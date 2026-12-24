package com.ledgerline.common;

import java.time.Instant;



/**
 * Standard error response returned by all Ledgerline services when something fails.
 *
 * <p>Having one shared shape ensures every service returns the exact same JSON fields:
 * timestamp, status, code, message, path, and correlationId.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path,
        String correlationId
) {

    public ApiErrorResponse(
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

    public static ApiErrorResponse of(
            int status,
            String code,
            String message,
            String path,
            String correlationId
    ) {
        return new ApiErrorResponse(Instant.now(), status, code, message, path, correlationId);
    }
}
