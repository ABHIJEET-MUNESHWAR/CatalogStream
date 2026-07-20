package com.abhijeet.catalogstream.domain.model;

import java.util.Currency;

/**
 * Fixed-point monetary amount stored as an integer number of minor units (e.g. cents) together
 * with an ISO-4217 currency. Avoids floating-point drift on catalog prices.
 *
 * @param amountMinor amount in minor units (may be zero; never assumed negative for prices)
 * @param currency    ISO-4217 currency code (e.g. {@code "USD"})
 */
public record Money(long amountMinor, String currency) implements Comparable<Money> {

    private static final long MINOR_PER_MAJOR = 100L;

    public Money {
        if (currency == null || currency.length() != 3) {
            throw new IllegalArgumentException("currency must be a 3-letter ISO-4217 code");
        }
        Currency.getInstance(currency);
    }

    public static Money ofMinor(long amountMinor, String currency) {
        return new Money(amountMinor, currency);
    }

    public static Money ofMajor(double amountMajor, String currency) {
        return new Money(Math.round(amountMajor * MINOR_PER_MAJOR), currency);
    }

    public static Money zero(String currency) {
        return new Money(0L, currency);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.addExact(amountMinor, other.amountMinor), currency);
    }

    public boolean isNegative() {
        return amountMinor < 0;
    }

    public Money orZeroIfNegative() {
        return isNegative() ? zero(currency) : this;
    }

    public double toMajor() {
        return (double) amountMinor / MINOR_PER_MAJOR;
    }

    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "currency mismatch: %s vs %s".formatted(currency, other.currency));
        }
    }

    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return Long.compare(amountMinor, other.amountMinor);
    }
}
