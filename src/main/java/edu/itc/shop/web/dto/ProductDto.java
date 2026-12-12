package edu.itc.shop.web.dto;

import edu.itc.shop.domain.Product;

/**
 * A product as the REST API shows it.
 */
public record ProductDto(Long id, String sku, String name, int priceCents, int stock) {

    public static ProductDto from(Product product) {
        return new ProductDto(product.id(), product.sku(), product.name(), product.priceCents(), product.stock());
    }
}
