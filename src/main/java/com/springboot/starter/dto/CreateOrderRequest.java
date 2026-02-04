package com.springboot.starter.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;

public class CreateOrderRequest {
    
    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    private List<OrderLineItem> items;
    
    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;

    public CreateOrderRequest() {}

    public CreateOrderRequest(List<OrderLineItem> items) {
        this.items = items;
    }

    public List<OrderLineItem> getItems() { return items; }
    public void setItems(List<OrderLineItem> items) { this.items = items; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static class OrderLineItem {
        @NotBlank(message = "Book ISBN is required")
        private String bookIsbn;
        
        @Min(value = 1, message = "Quantity must be at least 1")
        private int quantity;

        public OrderLineItem() {}

        public OrderLineItem(String bookIsbn, int quantity) {
            this.bookIsbn = bookIsbn;
            this.quantity = quantity;
        }

        public String getBookIsbn() { return bookIsbn; }
        public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }
}
