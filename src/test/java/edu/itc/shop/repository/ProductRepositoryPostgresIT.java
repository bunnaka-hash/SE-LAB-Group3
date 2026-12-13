package edu.itc.shop.repository;

import edu.itc.shop.domain.Product;
import edu.itc.shop.testing.Products;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static edu.itc.shop.testing.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * The repository against a real PostgreSQL 17 in a container. {@code @ServiceConnection} wires the
 * datasource, so no {@code spring.datasource.*} property is needed.
 * Without Docker the whole class is reported as skipped, not failed: that is the H2 fallback.
 */
@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
class ProductRepositoryPostgresIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    ProductRepository repo;

    @Test
    void derivedQueryRunsOnRealPostgres() {
        repo.save(Products.keyboard());
        repo.save(Products.soldOutMouse());

        assertThat(repo.findByNameContainingIgnoreCase("KEYBOARD"))
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }

    /** {@code searchByPattern} is a native query with ILIKE: PostgreSQL syntax. */
    @Test
    void ilikePatternSearchIsCaseInsensitiveAndSortedByName() {
        repo.save(aProduct().withSku("CB-01").withName("USB-C cable").build());
        repo.save(aProduct().withSku("AC-01").withName("Audio CABLE").build());
        repo.save(aProduct().withSku("KB-01").withName("Mechanical Keyboard").build());

        // "_" is exactly one character, and the case of the pattern does not matter
        assertThat(repo.searchByPattern("usb-_ CABLE"))
                .extracting(Product::sku)
                .containsExactly("CB-01");

        // "%" is any text; the result is sorted by name
        assertThat(repo.searchByPattern("%cable"))
                .extracting(Product::sku)
                .containsExactly("AC-01", "CB-01");

        assertThat(repo.searchByPattern("%KEY%"))
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }
}
