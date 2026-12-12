package edu.itc.shop.service;

import edu.itc.shop.domain.Money;

/**
 * One line of a price breakdown: a label such as {@code "VAT 20 %"} and its amount.
 */
public record PriceLine(String label, Money amount) {
}
