package edu.itc.shop.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * A product of the shop, stored in the table {@code product}.
 *
 * <p>Rules:
 * <ul>
 *   <li>The SKU (stock keeping unit, for example {@code KB-01}) is required and unique.</li>
 *   <li>The name is required.</li>
 *   <li>The price is kept in cents ({@code 4990} is 49.90) and is never negative.</li>
 *   <li>A new product starts with a stock of zero or more.</li>
 * </ul>
 *
 * <p>The accessors have no {@code get} prefix: {@code product.sku()}, {@code product.stock()}.
 */
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int priceCents;

    @Column(nullable = false)
    private int stock;

    private Instant createdAt;

    /** For JPA only. */
    protected Product() {
    }

    /** A product without stock. */
    public Product(String sku, String name, int priceCents) {
        this(sku, name, priceCents, 0);
    }

    public Product(String sku, String name, int priceCents, int stock) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("The SKU must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The name must not be blank");
        }
        if (priceCents < 0) {
            throw new IllegalArgumentException("The price must not be negative: " + priceCents);
        }
        if (stock < 0) {
            throw new IllegalArgumentException("The stock must not be negative: " + stock);
        }
        this.sku = sku;
        this.name = name;
        this.priceCents = priceCents;
        this.stock = stock;
    }

    /** The database id; {@code null} until the product has been saved. */
    public Long id() {
        return id;
    }

    public String sku() {
        return sku;
    }

    public String name() {
        return name;
    }

    public int priceCents() {
        return priceCents;
    }

    public int stock() {
        return stock;
    }

    /** When the product was created; {@code null} if nobody recorded it. */
    public Instant createdAt() {
        return createdAt;
    }

    /** Records when the product was created. */
    public void created(Instant when) {
        this.createdAt = when;
    }

    /**
     * Adds {@code delta} units to the stock; a negative delta removes units.
     * This method does not check anything: the caller decides whether the change is allowed.
     */
    public void changeStock(int delta) {
        this.stock += delta;
    }
}
