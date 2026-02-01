package com.springboot.starter.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false, name = "book_isbn")
    private String bookIsbn;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, name = "price_at_purchase")
    private BigDecimal priceAtPurchase;

    @Column(name = "created_at")
    private Instant createdAt;

    // Constructors
    public OrderItem() {}

    public OrderItem(String bookIsbn, int quantity, BigDecimal priceAtPurchase) {
        this.bookIsbn = bookIsbn;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
        this.createdAt = Instant.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public String getBookIsbn() { return bookIsbn; }
    public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(BigDecimal priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
