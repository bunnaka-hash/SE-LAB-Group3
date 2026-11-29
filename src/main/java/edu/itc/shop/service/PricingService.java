package edu.itc.shop.service;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.PriceLine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public final class PricingService {

    private final TaxTable taxTable;

    public PricingService(TaxTable taxTable) {
        this.taxTable = Objects.requireNonNull(taxTable, "taxTable");
    }

    public Money gross(Money net, String country) {
        int rate = taxTable.rateFor(country);
        BigDecimal vat = net.amount().multiply(BigDecimal.valueOf(rate))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return Money.of(net.amount().add(vat).toPlainString(), net.currency());
    }

    public List<PriceLine> breakdown(Money net, String country) {
        int rate = taxTable.rateFor(country);
        BigDecimal vatAmount = net.amount().multiply(BigDecimal.valueOf(rate))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        Money vat = Money.of(vatAmount.toPlainString(), net.currency());
        Money gross = net.plus(vat);
        return List.of(
                new PriceLine("net", net),
                new PriceLine("VAT " + rate + " %", vat),
                new PriceLine("gross", gross));
    }
}
