
package edu.itc.shop.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.testing.Products;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository repo;
    @Mock PriceClient prices;
    @Captor ArgumentCaptor<Product> savedProduct;

    final Clock clock = Clock.fixed(
            Instant.parse("2026-09-25T10:00:00Z"),
            ZoneOffset.UTC
    );

    ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repo, prices, clock);
    }

    @Test
    void createFetchesThePriceThenSavesTheProduct() {
        when(prices.currentPrice("KB-01")).thenReturn(Money.of("49.90"));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductDto dto = service.create(
                new CreateProduct("KB-01", "Mechanical Keyboard")
        );

        verify(repo).save(savedProduct.capture());
        Product saved = savedProduct.getValue();

        assertThat(saved.sku()).isEqualTo("KB-01");
        assertThat(saved.priceCents()).isEqualTo(4990);
        assertThat(saved.createdAt()).isEqualTo(clock.instant());

        InOrder inOrder = inOrder(prices, repo);
        inOrder.verify(prices).currentPrice("KB-01");
        inOrder.verify(repo).save(any(Product.class));

        assertThat(dto.priceCents()).isEqualTo(4990);
    }

    @Test
    void createDoesNotSaveWhenThePriceApiIsDown() {
        when(prices.currentPrice("KB-01"))
                .thenThrow(new PriceUnavailableException("503"));

        assertThatThrownBy(() -> service.create(
                new CreateProduct("KB-01", "Mechanical Keyboard")
        ))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessageContaining("503");

        verify(repo, never()).save(any());
    }

    @Test
    void getThrowsWhenProductIsMissing() {
        when(repo.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product 42 not found");
    }

    @Test
    void getReturnsExistingProduct() {
        Product kb = Products.keyboard();
        when(repo.findById(1L)).thenReturn(Optional.of(kb));

        assertThat(service.get(1L).priceCents()).isEqualTo(4990);
    }

    @Test
    void restockRejectsNegativeAmountBeyondStock() {
        when(repo.findById(7L)).thenReturn(Optional.of(Products.keyboard()));

        assertThatThrownBy(() -> service.restock(7L, -10))
                .isInstanceOf(InsufficientStockException.class);

        verifyNoInteractions(prices);
    }
}
