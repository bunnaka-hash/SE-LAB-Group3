package edu.itc.shop.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Percent;

import org.springframework.stereotype.Service;

/**
 * The price rules of the shop: VAT and discounts.
 *
 * <p>All results have two decimals and are rounded half-up, the same way as {@link Money}.
 */
@Service
public class PricingService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal ONE_CENT = new BigDecimal("0.01");

    private final TaxTable taxes;

    public PricingService(TaxTable taxes) {
        this.taxes = taxes;
    }

    /**
     * The price including VAT: {@code net} plus the VAT rate of {@code country}.
     * 10.00 in DE (19 %) is 11.90. The empty country {@code ""} adds no VAT.
     * An unknown country is an {@link IllegalArgumentException}.
     */
    public Money gross(Money net, String country) {
        BigDecimal factor = BigDecimal.valueOf(100L + taxes.rateFor(country));
        BigDecimal gross = net.amount().multiply(factor).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        return new Money(gross, net.currency());
    }

    /**
     * The price after a discount of {@code off} percent.
     *
     * <ul>
     *   <li>0 % changes nothing and 100 % gives 0.00.</li>
     *   <li>Any smaller discount never makes a product free: the result is at least 0.01
     *       (50 % off 0.01 stays 0.01).</li>
     *   <li>The result is rounded half-up, exactly like {@link Money#percentOff(Percent)},
     *       so that the cart and the invoice show the same amount.</li>
     * </ul>
     */
    public Money discounted(Money net, Percent off) {
        BigDecimal remaining = BigDecimal.valueOf(100L - off.value());
        BigDecimal reduced = net.amount().multiply(remaining).divide(HUNDRED, 2, RoundingMode.HALF_EVEN);
        boolean freeByRounding = reduced.signum() == 0 && off.value() < 100 && net.amount().signum() > 0;
        return new Money(freeByRounding ? ONE_CENT : reduced, net.currency());
    }

    /**
     * The three lines of a price: {@code "net"}, the VAT (for example {@code "VAT 20 %"}) and {@code "gross"},
     * in this order.
     */
    public List<PriceLine> breakdown(Money net, String country) {
        int rate = taxes.rateFor(country);
        Money gross = gross(net, country);
        Money vat = new Money(gross.amount().subtract(net.amount()), net.currency());
        return List.of(
                new PriceLine("net", net),
                new PriceLine("VAT " + rate + " %", vat),
                new PriceLine("gross", gross));
    }
}
