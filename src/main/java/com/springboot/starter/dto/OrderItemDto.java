package com.springboot.starter.dto;

import java.math.BigDecimal;

public class OrderItemDto {
    private String bookIsbn;
    private String bookTitle;
    private int quantity;
    private BigDecimal priceAtPurchase;

    public OrderItemDto() {}

    public OrderItemDto(String bookIsbn, String bookTitle, int quantity, BigDecimal priceAtPurchase) {
        this.bookIsbn = bookIsbn;
        this.bookTitle = bookTitle;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }

    public String getBookIsbn() { return bookIsbn; }
    public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(BigDecimal priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; }
}
