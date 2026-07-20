package com.abhijeet.catalogstream.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void ofMinorStoresRawMinorUnits() {
        Money money = Money.ofMinor(1299, "USD");
        assertThat(money.amountMinor()).isEqualTo(1299);
        assertThat(money.currency()).isEqualTo("USD");
    }

    @Test
    void ofMajorRoundsToNearestMinorUnit() {
        assertThat(Money.ofMajor(12.995, "USD").amountMinor()).isEqualTo(1300);
        assertThat(Money.ofMajor(12.994, "USD").amountMinor()).isEqualTo(1299);
    }

    @Test
    void zeroHasNoAmount() {
        assertThat(Money.zero("EUR").amountMinor()).isZero();
    }

    @Test
    void plusAddsSameCurrency() {
        assertThat(Money.ofMinor(100, "USD").plus(Money.ofMinor(50, "USD")))
                .isEqualTo(Money.ofMinor(150, "USD"));
    }

    @Test
    void plusRejectsCurrencyMismatch() {
        assertThatThrownBy(() -> Money.ofMinor(100, "USD").plus(Money.ofMinor(50, "EUR")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("currency mismatch");
    }

    @Test
    void negativeDetectionAndClamp() {
        Money negative = Money.ofMinor(-5, "USD");
        assertThat(negative.isNegative()).isTrue();
        assertThat(negative.orZeroIfNegative()).isEqualTo(Money.zero("USD"));
        assertThat(Money.ofMinor(5, "USD").orZeroIfNegative()).isEqualTo(Money.ofMinor(5, "USD"));
    }

    @Test
    void toMajorConvertsMinorUnits() {
        assertThat(Money.ofMinor(1250, "USD").toMajor()).isEqualTo(12.5);
    }

    @Test
    void compareToOrdersByAmount() {
        assertThat(Money.ofMinor(100, "USD")).isGreaterThan(Money.ofMinor(50, "USD"));
        assertThat(Money.ofMinor(50, "USD")).isLessThan(Money.ofMinor(100, "USD"));
    }

    @Test
    void rejectsInvalidCurrency() {
        assertThatThrownBy(() -> Money.ofMinor(100, "US"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
