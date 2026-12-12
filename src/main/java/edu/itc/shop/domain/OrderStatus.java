package edu.itc.shop.domain;

/**
 * The life cycle of an order: NEW, then PAID, then SHIPPED. An order can be CANCELLED instead.
 */
public enum OrderStatus {
    NEW,
    PAID,
    SHIPPED,
    CANCELLED;

    /** Only a new order can still be changed by the customer. */
    public boolean isEditable() {
        return this == NEW;
    }
}
