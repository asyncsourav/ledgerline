package com.ledgerline.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;



class ApiErrorResponseTest {

    @Test
    void createsConsistentErrorPayload() {
        ApiErrorResponse error = ApiErrorResponse.of(
                422,
                "IDEMPOTENCY_KEY_MISMATCH",
                "Idempotency-Key reused with different request payload",
                "/v1/payments",
                "req-123"
        );

        assertThat(error.timestamp()).isNotNull();
        assertThat(error.status()).isEqualTo(422);
        assertThat(error.code()).isEqualTo("IDEMPOTENCY_KEY_MISMATCH");
        assertThat(error.message()).isEqualTo("Idempotency-Key reused with different request payload");
        assertThat(error.path()).isEqualTo("/v1/payments");
        assertThat(error.correlationId()).isEqualTo("req-123");
    }

    @Test
    void rejectsBlankCodeOrMessage() {
        assertThatThrownBy(() -> ApiErrorResponse.of(400, " ", "Bad input", "/v1/payments", "req-1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ApiErrorResponse.of(400, "BAD_REQUEST", "", "/v1/payments", "req-1"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
