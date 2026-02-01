package com.springboot.starter.dto;

import java.math.BigDecimal;

public class BookV2Dto {
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private String description;
    private String category;
    private BigDecimal price;
    private int availableQuantity;

    public BookV2Dto() {}

    public BookV2Dto(String isbn, String title, String author, String publisher,
                     String description, String category, BigDecimal price, int availableQuantity) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.description = description;
        this.category = category;
        this.price = price;
        this.availableQuantity = availableQuantity;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }
}
