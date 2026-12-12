package edu.itc.shop.service;

/**
 * More units were to be removed than the product has in stock. The REST API answers 409.
 */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(long productId, int stock, int requested) {
        super("Product " + productId + " has " + stock + " in stock, cannot remove " + requested);
    }
}
