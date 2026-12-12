package edu.itc.shop.service;

/**
 * No product has this id. The message is {@code "Product 42 not found"}; the REST API answers 404.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(long id) {
        super("Product " + id + " not found");
    }
}
