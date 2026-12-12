package edu.itc.shop.service;

import edu.itc.shop.domain.Money;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Pricing service")
class PricingServiceTest {

    private static TaxTable taxTable;

    private PricingService pricingService;

    @BeforeAll
    static void loadTaxTable() {
        taxTable = TaxTable.load("eu-2026");
    }

    @BeforeEach
    void createPricingService() {
        pricingService = new PricingService(taxTable);
    }

    @AfterEach
    void clearPricingService() {
        pricingService = null;
    }

    @Test
    @DisplayName("gross() includes German VAT")
    void grossIncludesGermanVat() {
        Money net = Money.of("10.00");

        assertAll("gross",
                () -> assertEquals(Money.of("11.90"), pricingService.gross(net, "DE")),
                () -> assertEquals(Money.EUR, pricingService.gross(net, "DE").currency()),
                () -> assertEquals(3, pricingService.breakdown(net, "DE").size()));
    }

    @Test
    @DisplayName("breakdown() returns net, VAT, and gross lines for France")
    void breakdownReturnsFrenchPriceLines() {
        assertThat(pricingService.breakdown(Money.of("100.00"), "FR"))
                .extracting(PriceLine::label, PriceLine::amount)
                .containsExactly(
                        tuple("net", Money.of("100.00")),
                        tuple("VAT 20 %", Money.of("20.00")),
                        tuple("gross", Money.of("120.00")));
    }

    @Test
    @DisplayName("gross() adds no VAT for an empty country")
    void grossAddsNoVatForEmptyCountry() {
        assertEquals(Money.of("10.00"), pricingService.gross(Money.of("10.00"), ""));
    }

    @Nested
    @DisplayName("WhenCountryIsUnknown")
    class WhenCountryIsUnknown {

        @Test
        @DisplayName("gross() reports the unknown country")
        void grossReportsUnknownCountry() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> pricingService.gross(Money.of("10.00"), "XX"));

            assertThat(exception.getMessage()).contains("XX");
        }
    }
}
