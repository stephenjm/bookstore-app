package com.springboot.starter.dto;

import java.math.BigDecimal;

public class CartItemDto {
    private String bookIsbn;
    private String bookTitle;
    private int quantity;
    private BigDecimal price;
    private BigDecimal subtotal;

    public CartItemDto() {}

    public CartItemDto(String bookIsbn, String bookTitle, int quantity, BigDecimal price) {
        this.bookIsbn = bookIsbn;
        this.bookTitle = bookTitle;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = price.multiply(new BigDecimal(quantity));
    }

    public String getBookIsbn() { return bookIsbn; }
    public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
