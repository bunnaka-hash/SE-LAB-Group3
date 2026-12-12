package edu.itc.shop.service;

/**
 * The external price API could not give a price. The REST API answers 503.
 */
public class PriceUnavailableException extends RuntimeException {

    public PriceUnavailableException(String message) {
        super(message);
    }
}
