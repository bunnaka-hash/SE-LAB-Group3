package edu.itc.shop.service;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.PriceLine;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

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
        taxTable = TaxTable.load();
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
    @DisplayName("calculates gross price and breakdown")
    void calculatesGrossPrice() {
        Money net = Money.of("10.00");
        Money gross = pricingService.gross(net, "DE");

        assertAll("gross",
                () -> assertEquals(new BigDecimal("11.90"), gross.amount()),
                () -> assertEquals("EUR", gross.currency()),
                () -> assertEquals(3, pricingService.breakdown(net, "DE").size()));
    }

    @Test
    @DisplayName("breaks down French VAT")
    void breaksDownFrenchVat() {
        List<PriceLine> lines = pricingService.breakdown(Money.of("100.00"), "FR");

        assertThat(lines)
                .extracting(PriceLine::label, PriceLine::amount)
                .containsExactly(
                        tuple("net", Money.of("100.00")),
                        tuple("VAT 20 %", Money.of("20.00")),
                        tuple("gross", Money.of("120.00")));
    }

    @Nested
    @DisplayName("WhenCountryIsUnknown")
    class WhenCountryIsUnknown {

        @Test
        @DisplayName("reports the unknown country")
        void reportsUnknownCountry() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> pricingService.gross(Money.of("10.00"), "XX"));
            assertThat(exception).hasMessageContaining("XX");
        }
    }
}
