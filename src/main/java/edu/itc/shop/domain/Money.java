package edu.itc.shop.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * An amount of money in one currency.
 *
 * <p>Rules:
 * <ul>
 *   <li>The amount always has exactly two decimals. More decimals are rounded <em>half-up</em>:
 *       {@code 10.005} becomes {@code 10.01}.</li>
 *   <li>The amount is never negative.</li>
 *   <li>Two amounts can only be added when they have the same currency.</li>
 * </ul>
 *
 * <p>A {@code Money} never changes: every operation returns a new object.
 */
public record Money(BigDecimal amount, Currency currency) {

    /** The currency of {@link #of(String)}. */
    public static final Currency EUR = Currency.getInstance("EUR");

    /** Nothing, in euro. */
    public static final Money ZERO = Money.of("0");

    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        amount = amount.setScale(2, RoundingMode.HALF_UP);
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Money must not be negative: " + amount);
        }
    }

    /** An amount in euro, for example {@code Money.of("49.90")}. */
    public static Money of(String amount) {
        return new Money(new BigDecimal(amount), EUR);
    }

    /** The sum of this amount and {@code other}. Both must have the same currency. */
    public Money plus(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Cannot add " + other.currency + " to " + currency + ": the currencies differ");
        }
        return new Money(amount.add(other.amount), currency);
    }

    /** This amount {@code factor} times, for example the price of three units. */
    public Money times(int factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)), currency);
    }

    /** This amount reduced by {@code percent}: 15 % off 100.00 is 85.00. The result is rounded half-up. */
    public Money percentOff(Percent percent) {
        BigDecimal remaining = BigDecimal.valueOf(100L - percent.value());
        return new Money(amount.multiply(remaining).movePointLeft(2), currency);
    }
}
