package edu.itc.shop.regression;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Percent;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.service.InsufficientStockException;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.service.PricingService;
import edu.itc.shop.service.ProductService;
import edu.itc.shop.service.TaxTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.util.Optional;

import static edu.itc.shop.testing.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegressionTest {

    @Mock
    ProductRepository repo;
    @Mock
    PriceClient prices;
    ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repo, prices, Clock.systemUTC());
    }

    /**
     * Bug #101: "Restocking with a negative delta larger than the stock leaves the
     * stock negative."
     */
    @Test
    void bug101_restockBelowZeroIsRejectedAndStockIsUnchanged() {
        Product p = aProduct().withStock(5).build();
        when(repo.findById(1L)).thenReturn(Optional.of(p));

        assertThatThrownBy(() -> service.restock(1L, -6))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(p.stock()).isEqualTo(5);
        verify(repo, never()).save(any());
    }

    /**
     * Bug #102: "Searching 'keyboard ' with a trailing space returns nothing,
     * although the product exists."
     */
    @Test
    void bug102_searchIgnoresTrailingSpace() {
        service.search("keyboard ");

        verify(repo).findByNameContainingIgnoreCase("keyboard");
    }

    /**
     * Bug #103: "A 33 % discount on 10.00 shows 6.69 in the cart but 6.70 on the
     * invoice."
     */
    @Test
    void bug103_discountRoundsHalfUp() {
        PricingService pricing = new PricingService(TaxTable.load("eu-2026"));

        assertThat(pricing.discounted(Money.of("10.00"), Percent.of(33)))
                .isEqualTo(Money.of("6.70"));
        // 0.025 is a tie: HALF_UP gives 0.03, HALF_EVEN gives 0.02
        assertThat(pricing.discounted(Money.of("0.05"), Percent.of(50)))
                .isEqualTo(Money.of("0.03"));
    }
}