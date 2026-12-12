package edu.itc.shop.testing;

import edu.itc.shop.service.Product;
import java.util.concurrent.atomic.AtomicInteger;

public class ProductBuilder {
    private static final AtomicInteger SEQ = new AtomicInteger();

    private String sku = "SKU-" + SEQ.incrementAndGet();   // unique default
    private String name = "Default product";
    private long priceCents = 1000;
    private int stock = 10;

    public static ProductBuilder aProduct() { return new ProductBuilder(); }

    public ProductBuilder withSku(String sku) { this.sku = sku; return this; }
    public ProductBuilder withName(String name) { this.name = name; return this; }
    public ProductBuilder withPriceCents(long c) { this.priceCents = c; return this; }
    public ProductBuilder withStock(int stock) { this.stock = stock; return this; }

    public Product build() {
        Product p = new Product();            // adapt to your constructor/setters
        p.setSku(sku);
        p.setName(name);
        p.setPriceCents(priceCents);
        p.setStock(stock);
        return p;
    }
}