package edu.itc.shop.domain;

import java.math.BigDecimal;
import java.util.Currency;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Money")
class MoneyTest {

    @Test
    @DisplayName("of() keeps two decimals")
    void ofKeepsScale() {
        Money money = Money.of("10");

        assertEquals(2, money.amount().scale());
        assertEquals(new BigDecimal("10.00"), money.amount());
    }

    @Test
    @DisplayName("plus() adds amounts in the same currency")
    void plusAddsAmounts() {
        assertEquals(Money.of("15.75"), Money.of("10.25").plus(Money.of("5.50")));
    }

    @Test
    @DisplayName("times() multiplies the amount")
    void timesMultipliesAmount() {
        assertEquals(Money.of("30.00"), Money.of("10.00").times(3));
    }

    @Test
    @DisplayName("negative amounts are rejected")
    void negativeAmountIsRejected() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Money.of("-1.00"));

        assertTrue(exception.getMessage().contains("negative"));
    }

    @Test
    @DisplayName("plus() rejects different currencies")
    void plusRejectsDifferentCurrencies() {
        Money dollars = new Money(new BigDecimal("1.00"), Currency.getInstance("USD"));

        assertThrows(IllegalArgumentException.class, () -> Money.of("1.00").plus(dollars));
    }

    @Nested
    @DisplayName("rounding")
    class Rounding {

        @Test
        @DisplayName("rounds half-up to two decimals")
        void roundsHalfUp() {
            assertEquals(Money.of("10.01"), Money.of("10.005"));
        }

        @Test
        @DisplayName("percentOff() subtracts the discount")
        void percentOffSubtractsDiscount() {
            assertEquals(Money.of("85.00"), Money.of("100.00").percentOff(Percent.of(15)));
        }
    }
}
