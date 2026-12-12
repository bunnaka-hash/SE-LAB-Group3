package edu.itc.shop.domain;

/**
 * A whole percentage between 0 and 100, both included. Used for discounts.
 */
public record Percent(int value) {

    public Percent {
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException("A percentage is between 0 and 100: " + value);
        }
    }

    public static Percent of(int value) {
        return new Percent(value);
    }
}
