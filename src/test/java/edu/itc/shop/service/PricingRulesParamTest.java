package edu.itc.shop.service;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.OrderStatus;
import edu.itc.shop.domain.Percent;
import edu.itc.shop.domain.Product;

import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.junit.jupiter.api.Assertions.*;

class PricingRulesParamTest {

    static final TaxTable taxes = TaxTable.load("eu-2026");
    final PricingService pricing = new PricingService(taxes);

    // ---- VAT rates: inline table --------------------------------------------

    @ParameterizedTest(name = "[{index}] {0} -> {1} %")
    @CsvSource({
        "DE, 19",
        "FR, 20",
        "IE, 23",
        "'', 0"          // quoted '' = empty string; an unquoted empty cell would be null
    })
    void vatRatePerCountry(String country, int expectedRate) {
        assertEquals(expectedRate, taxes.rateFor(country));
    }

    // ---- Same table from a CSV file, now with net and gross -----------------

    @ParameterizedTest(name = "[{index}] {0} in ''{1}'' -> {2}")
    @CsvFileSource(resources = "/fixtures/tax-rates.csv", numLinesToSkip = 1)
    void grossFromCsvFile(String net, String country, String expectedGross) {
        // the empty country cell in the file arrives as null
        String c = Objects.requireNonNullElse(country, "");

        Money gross = pricing.gross(Money.of(net), c);

        assertEquals(Money.of(expectedGross), gross,
                () -> "gross of " + net + " for country '" + c + "'");
    }

    // ---- Discounts, including edge cases ------------------------------------

    @ParameterizedTest(name = "[{index}] {1} off {0} -> {2}")
    @MethodSource("discountCases")
    void discountIsApplied(Money net, Percent off, Money expected) {
        assertEquals(expected, pricing.discounted(net, off));
    }

    static Stream<Arguments> discountCases() {
        return Stream.of(
            arguments(Money.of("100.00"), Percent.of(0),   Money.of("100.00")), // no discount
            arguments(Money.of("100.00"), Percent.of(15),  Money.of("85.00")),  // ordinary case
            arguments(Money.of("0.01"),   Percent.of(50),  Money.of("0.01")),   // 0.005 rounds half-up
            arguments(Money.of("100.00"), Percent.of(100), Money.of("0.00")),   // everything off
            arguments(Money.of("10.00"),  Percent.of(33),  Money.of("6.70"))    // 10 - 3.30, half-up
        );
    }

    // ---- Blank SKU -----------------------------------------------------------

    @ParameterizedTest(name = "[{index}] sku = \"{0}\" is rejected")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void blankSkuIsRejected(String sku) {
        assertThrows(IllegalArgumentException.class, () -> new Product(sku, "Name", 100));
    }

    // ---- Order status --------------------------------------------------------

    @ParameterizedTest(name = "[{index}] {0} is not editable")
    @EnumSource(value = OrderStatus.class, names = {"PAID", "SHIPPED", "CANCELLED"})
    void closedStatusesAreNotEditable(OrderStatus status) {
        assertFalse(status.isEditable());
    }

    @ParameterizedTest(name = "[{index}] {0} is editable")
    @EnumSource(value = OrderStatus.class,
                names = {"PAID", "SHIPPED", "CANCELLED"},
                mode = EnumSource.Mode.EXCLUDE)
    void openStatusesAreEditable(OrderStatus status) {
        assertTrue(status.isEditable());
    }
}
