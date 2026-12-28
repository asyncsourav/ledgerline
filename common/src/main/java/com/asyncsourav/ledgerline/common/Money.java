package com.asyncsourav.ledgerline.common;

public record Money(long minorUnits, String currency) implements Comparable<Money> {

    public Money(long minorUnits, String currency) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency cannot be null or empty");
        }

        this.minorUnits = minorUnits;
        this.currency = currency.trim().toUpperCase();
    }

    public Money add(Money other) {
        checkSameCurrency(other);

        long total = Math.addExact(this.minorUnits, other.minorUnits);
        return new Money(total, this.currency);
    }

    public Money subtract(Money other) {
        checkSameCurrency(other);

        long difference = Math.subtractExact(this.minorUnits, other.minorUnits);
        return new Money(difference, this.currency);
    }

    @Override
    public int compareTo(Money other) {
        checkSameCurrency(other);
        return Long.compare(this.minorUnits, other.minorUnits);
    }

    private void checkSameCurrency(Money other) {
        if (other == null) {
            throw new IllegalArgumentException("Other money value cannot be null");
        }
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Currency mismatch: cannot mix " + this.currency + " and " + other.currency);
        }
    }
}
