package edu.itc.shop.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The body of {@code POST /api/products}. The price is not part of it: it comes from the price API.
 */
public record CreateProduct(
        @NotBlank @Size(max = 40) String sku,
        @NotBlank String name) {
}
