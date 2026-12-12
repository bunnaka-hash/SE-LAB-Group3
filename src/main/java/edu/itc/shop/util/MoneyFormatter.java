package edu.itc.shop.util;

import java.text.NumberFormat;
import java.util.Locale;

import edu.itc.shop.domain.Money;

/**
 * Writes an amount the way a country writes it: {@code new MoneyFormatter(Locale.GERMANY)} formats
 * 49.90 euro as {@code "49,90 €"}.
 *
 * <p>Java puts a non-breaking space between the number and the currency sign. The formatter replaces it
 * with a normal space, so the text is easy to compare and to search for.
 */
public class MoneyFormatter {

    private final Locale locale;

    public MoneyFormatter(Locale locale) {
        this.locale = locale;
    }

    public String format(Money money) {
        NumberFormat format = NumberFormat.getCurrencyInstance(locale);
        format.setCurrency(money.currency());
        return format.format(money.amount())
                .replace(' ', ' ')
                .replace(' ', ' ');
    }
}
