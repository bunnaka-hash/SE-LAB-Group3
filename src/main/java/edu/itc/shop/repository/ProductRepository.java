package edu.itc.shop.repository;

import java.util.List;
import java.util.Optional;

import edu.itc.shop.domain.Product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Database access for {@link Product}. Spring Data writes the implementation from the method names.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Products whose name contains {@code part}; upper and lower case do not matter. */
    List<Product> findByNameContainingIgnoreCase(String part);

    /** How many products cost less than {@code priceCents}. */
    long countByPriceCentsLessThan(int priceCents);

    /** The product with exactly this SKU. */
    Optional<Product> findBySku(String sku);

    /**
     * Products whose name matches an SQL pattern, ignoring case, sorted by name.
     * {@code %} stands for any text and {@code _} for one character: {@code "%key%"}, {@code "usb-_ cable"}.
     *
     * <p>This is a native query: it uses {@code ILIKE}, which is PostgreSQL syntax.
     */
    @Query(value = "select * from product where name ilike :pattern order by name", nativeQuery = true)
    List<Product> searchByPattern(@Param("pattern") String pattern);
}
