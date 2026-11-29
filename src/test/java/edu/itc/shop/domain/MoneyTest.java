package edu.itc.shop.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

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
    @DisplayName("adds amounts in the same currency")
    void addsAmounts() {
        assertEquals(Money.of("15.00"), Money.of("10.00").plus(Money.of("5.00")));
    }

    @Test
    @DisplayName("multiplies an amount")
    void multipliesAmount() {
        assertEquals(Money.of("30.00"), Money.of("10.00").times(3));
    }

    @Test
    @DisplayName("rejects negative amounts")
    void negativeAmountIsRejected() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class, () -> Money.of("-1.00"));
        assertTrue(exception.getMessage().contains("negative"));
    }

    @Test
    @DisplayName("does not add different currencies")
    void differentCurrenciesCannotBeAdded() {
        assertThrows(IllegalArgumentException.class,
                () -> Money.of("1.00", "EUR").plus(Money.of("1.00", "USD")));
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
        @DisplayName("applies a percentage discount")
        void appliesPercentOff() {
            assertEquals(Money.of("85.00"), Money.of("100.00").percentOff(Percent.of(15)));
        }
    }
}
