package com.springboot.starter.util;

import java.math.BigDecimal;

/**
 * Centralized constants for the application.
 * Eliminates magic numbers and strings throughout codebase.
 */
public class AppConstants {

    // ======================== Pagination ========================
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 50;

    // ======================== Validation ========================
    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = 1000;
    public static final int MIN_INITIAL_INVENTORY = 1;

    // ======================== Cache ========================
    public static final String CACHE_INVENTORY = "inventory";
    public static final String CACHE_BOOKS = "books";
    public static final int CACHE_TTL_HOURS = 2;

    // ======================== Defaults ========================
    public static final String DEFAULT_CATEGORY = "General";
    public static final BigDecimal DEFAULT_PRICE = new BigDecimal("9.99");
    public static final String DEFAULT_DESCRIPTION = "";
    public static final String UNKNOWN_TITLE = "Unknown";

    // ======================== Order Status ========================
    public static final String ORDER_STATUS_PENDING = "PENDING";
    public static final String ORDER_STATUS_COMPLETED = "COMPLETED";
    public static final String ORDER_STATUS_CANCELLED = "CANCELLED";

    // ======================== Error Messages ========================
    public static final String BOOK_NOT_FOUND = "Book not found: %s";
    public static final String INVENTORY_NOT_FOUND = "Inventory not found for ISBN: %s";
    public static final String INSUFFICIENT_INVENTORY = "Insufficient inventory for ISBN: %s. Available: %d, requested: %d";
    public static final String INVALID_QUANTITY_RANGE = "Quantity must be between %d and %d";
    public static final String QUANTITY_MUST_BE_POSITIVE = "Quantity must be greater than 0";
    public static final String INVENTORY_ALREADY_EXISTS = "Inventory already exists for this book";
    public static final String ORDER_NOT_FOUND = "Order not found";
    public static final String CART_NOT_FOUND = "Cart not found";
    public static final String ITEM_NOT_IN_CART = "Item not in cart";
    public static final String CANNOT_CANCEL_COMPLETED_ORDER = "Cannot cancel completed orders";
    public static final String ONLY_PENDING_CAN_BE_COMPLETED = "Only pending orders can be completed";
    public static final String ORDER_MUST_CONTAIN_ITEMS = "Order must contain at least one item";
    public static final String CART_ITEM_QUANTITY_EXCEEDED = "Cannot have more than %d of the same item in cart";

    private AppConstants() {
        // Prevent instantiation
    }
}
