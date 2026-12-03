package com.ledgerline.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;




class MoneyTest {

    @Test
    void normalizesCurrencyCodeToUppercaseIso() {
        Money money = Money.of(1500L, " inr ");

        assertThat(money.minorUnits()).isEqualTo(1500L);
        assertThat(money.currency()).isEqualTo("INR");
    }


    @Test
    void rejectsNullBlankOrUnknownCurrency() {
        assertThatThrownBy(() -> Money.of(100L, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Money.of(100L, "   "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Money.of(100L, "XYZ123"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Money.of(100L, "12A"))
                .isInstanceOf(IllegalArgumentException.class);
    }


    @Test
    void addsAndSubtractsSameCurrency() {
        Money a = Money.of(5000L, "INR");
        Money b = Money.of(1250L, "INR");

        assertThat(a.add(b)).isEqualTo(Money.of(6250L, "INR"));
        assertThat(a.subtract(b)).isEqualTo(Money.of(3750L, "INR"));
    }

    
    @Test
    void rejectsMixedCurrenciesOnArithmeticAndComparison() {
        Money inr = Money.of(1000L, "INR");
        Money usd = Money.of(1000L, "USD");

        assertThatThrownBy(() -> inr.add(usd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Currency mismatch");
        assertThatThrownBy(() -> inr.subtract(usd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Currency mismatch");
        assertThatThrownBy(() -> inr.compareTo(usd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Currency mismatch");
    }


    @Test
    void preventsSilentOverflowOnAddAndSubtract() {
        Money max = Money.of(Long.MAX_VALUE, "INR");
        Money one = Money.of(1L, "INR");

        assertThatThrownBy(() -> max.add(one))
                .isInstanceOf(ArithmeticException.class);

        Money min = Money.of(Long.MIN_VALUE, "INR");
        assertThatThrownBy(() -> min.subtract(one))
                .isInstanceOf(ArithmeticException.class);
    }


    @Test
    void comparesAndChecksSign() {
        Money zero = Money.zero("USD");
        Money small = Money.of(100L, "USD");
        Money large = Money.of(500L, "USD");
        Money negative = Money.of(-50L, "USD");

        assertThat(small.compareTo(large)).isNegative();
        assertThat(large.compareTo(small)).isPositive();
        assertThat(small.compareTo(Money.of(100L, "USD"))).isZero();

        assertThat(zero.isZero()).isTrue();
        assertThat(small.isPositive()).isTrue();
        assertThat(negative.isNegative()).isTrue();
    }
}
