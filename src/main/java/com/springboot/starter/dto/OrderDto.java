package com.springboot.starter.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderDto {
    private Long id;
    private Long userId;
    private Instant orderDate;
    private String status;
    private BigDecimal totalPrice;
    private String notes;
    private List<OrderItemDto> items;

    public OrderDto() {}

    public OrderDto(Long id, Long userId, Instant orderDate, String status,
                    BigDecimal totalPrice, List<OrderItemDto> items) {
        this.id = id;
        this.userId = userId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalPrice = totalPrice;
        this.items = items;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Instant getOrderDate() { return orderDate; }
    public void setOrderDate(Instant orderDate) { this.orderDate = orderDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<OrderItemDto> getItems() { return items; }
    public void setItems(List<OrderItemDto> items) { this.items = items; }
}
