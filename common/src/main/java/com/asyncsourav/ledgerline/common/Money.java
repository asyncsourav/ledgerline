package com.asyncsourav.ledgerline.common;

public record Money(long minorUnits, String currency) implements Comparable<Money> {

    public Money(long minorUnits, String currency) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency cannot be null or empty");
        }

        String cleanCurrency = currency.trim().toUpperCase();
        if (!isThreeUppercaseLetters(cleanCurrency)) {
            throw new IllegalArgumentException("Currency must be a 3-letter code like INR or USD");
        }

        this.minorUnits = minorUnits;
        this.currency = cleanCurrency;
    }

    public static Money of(long minorUnits, String currency) {
        return new Money(minorUnits, currency);
    }

    public static Money zero(String currency) {
        return new Money(0L, currency);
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

    public boolean isPositive() {
        return this.minorUnits > 0;
    }

    public boolean isNegative() {
        return this.minorUnits < 0;
    }

    public boolean isZero() {
        return this.minorUnits == 0;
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

    private static boolean isThreeUppercaseLetters(String code) {
        if (code.length() != 3) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (code.charAt(i) < 'A' || code.charAt(i) > 'Z') {
                return false;
            }
        }
        return true;
    }
}
