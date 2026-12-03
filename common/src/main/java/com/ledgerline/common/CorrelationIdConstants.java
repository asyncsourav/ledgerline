package com.ledgerline.common;

/**
 * Shared HTTP header names and SLF4J MDC keys used to trace a request and saga
 * across {@code payments-api}, {@code ledger-service}, and {@code bank-simulator}.
 */
public final class CorrelationIdConstants {

    public static final String CORRELATION_ID_HEADER = "X-Request-Id";
    public static final String SAGA_ID_HEADER = "X-Saga-Id";
    public static final String MDC_CORRELATION_ID_KEY = "correlationId";
    public static final String MDC_SAGA_ID_KEY = "sagaId";

    private CorrelationIdConstants() {
    }
}
