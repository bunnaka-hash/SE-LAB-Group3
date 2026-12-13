
package edu.itc.shop.repository;

import jakarta.persistence.PersistenceException;

import edu.itc.shop.domain.Product;
import edu.itc.shop.testing.ProductBuilder;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import jakarta.persistence.EntityManager;


// Import TestEntityManager using your IDE's auto-import if necessary.


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static edu.itc.shop.testing.ProductBuilder.aProduct;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired EntityManager em;

    @Autowired
    ProductRepository repo;

    @Test
    void findsByNameIgnoringCase() {
        em.persist(aProduct()
                .withSku("KB-01")
                .withName("Mechanical Keyboard")
                .build());

        em.persist(aProduct()
                .withSku("MS-01")
                .withName("Wireless Mouse")
                .build());

        em.flush();
        em.clear();

        var results = repo.findByNameContainingIgnoreCase("KEYBOARD");

        assertThat(results)
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }

    @Test
void duplicateSkuViolatesUniqueConstraint() {
    em.persist(
        aProduct().withSku("KB-01")
            .withName("Mechanical Keyboard").build()
    );
    em.flush();

    assertThatThrownBy(() -> {
        em.persist(
            aProduct().withSku("KB-01")
                .withName("Another Keyboard").build()
        );
        em.flush();
    }).isInstanceOf(PersistenceException.class);
}
}
