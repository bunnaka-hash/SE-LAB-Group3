package edu.itc.shop.domain;

public record Percent(int value) {

    public Percent {
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException("Percent must be between 0 and 100");
        }
    }

    public static Percent of(int value) {
        return new Percent(value);
    }
}
