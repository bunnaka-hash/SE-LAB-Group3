package edu.itc.shop.service;

import java.util.Map;

public final class TaxTable {

    private final Map<String, Integer> ratesByCountry;

    private TaxTable(Map<String, Integer> ratesByCountry) {
        this.ratesByCountry = Map.copyOf(ratesByCountry);
    }

    public static TaxTable load() {
        // rules: DE 19, FR 20, IE 23, "" (no country) 0, anything else throws
        return new TaxTable(Map.of("DE", 19, "FR", 20, "IE", 23, "", 0));
    }

    public int rateFor(String country) {
        Integer rate = ratesByCountry.get(country);
        if (rate == null) {
            throw new IllegalArgumentException("Unknown country: " + country);
        }
        return rate;
    }
}
