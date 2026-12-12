package edu.itc.shop.service;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

/**
 * Creates order numbers that cannot be guessed.
 *
 * <p>An order number is {@code ORD-} followed by 8 random characters, each a digit or an upper-case letter
 * (base 36), for example {@code ORD-7K2M9QXA}.
 */
@Component
public class IdGenerator {

    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int LENGTH = 8;

    private final SecureRandom random = new SecureRandom();

    public String nextOrderId() {
        StringBuilder id = new StringBuilder("ORD-");
        for (int i = 0; i < LENGTH; i++) {
            id.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return id.toString();
    }
}
