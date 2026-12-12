package edu.itc.shop.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * The VAT rates of one tax year, in whole percent, by two-letter country code.
 *
 * <p>The tables are files in {@code src/main/resources/tax}; {@code TaxTable.load("eu-2026")}
 * reads {@code tax/eu-2026.properties}.
 */
public record TaxTable(String name, Map<String, Integer> rates) {

    public TaxTable {
        rates = Map.copyOf(rates);
    }

    /** Reads the table {@code name}. An unknown name is an {@link IllegalArgumentException}. */
    public static TaxTable load(String name) {
        String file = "/tax/" + name + ".properties";
        try (InputStream in = TaxTable.class.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalArgumentException("Unknown tax table: " + name);
            }
            Properties properties = new Properties();
            properties.load(in);
            Map<String, Integer> rates = new TreeMap<>();
            for (String country : properties.stringPropertyNames()) {
                rates.put(country, Integer.valueOf(properties.getProperty(country).trim()));
            }
            return new TaxTable(name, rates);
        } catch (IOException ex) {
            throw new UncheckedIOException("Cannot read tax table " + name, ex);
        }
    }

    /**
     * The VAT rate of {@code country} in percent.
     *
     * <p>The empty country code {@code ""} means "no VAT" (for example a sale outside the EU) and gives 0.
     * Any other code that is not in the table, and {@code null}, is an {@link IllegalArgumentException}
     * whose message names the code.
     */
    public int rateFor(String country) {
        if (country != null && country.isEmpty()) {
            return 0;
        }
        Integer rate = country == null ? null : rates.get(country);
        if (rate == null) {
            throw new IllegalArgumentException("No VAT rate for country " + country + " in tax table " + name);
        }
        return rate;
    }
}
