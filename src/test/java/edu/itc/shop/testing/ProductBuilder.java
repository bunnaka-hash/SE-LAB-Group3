
package edu.itc.shop.testing;

import java.util.concurrent.atomic.AtomicInteger;

import edu.itc.shop.domain.Product;

public class ProductBuilder {

    private static final AtomicInteger SEQ = new AtomicInteger();

    private String sku = "SKU-" + SEQ.incrementAndGet();
    private String name = "Default product";
    private int priceCents = 1000;
    private int stock = 10;

    public static ProductBuilder aProduct() {
        return new ProductBuilder();
    }

    public ProductBuilder withSku(String sku) {
        this.sku = sku;
        return this;
    }

    public ProductBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ProductBuilder withPriceCents(int priceCents) {
        this.priceCents = priceCents;
        return this;
    }

    public ProductBuilder withStock(int stock) {
        this.stock = stock;
        return this;
    }

    public Product build() {
        return new Product(sku, name, priceCents, stock);
    }
}
