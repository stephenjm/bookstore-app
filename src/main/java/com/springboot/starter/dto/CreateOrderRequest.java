package com.springboot.starter.dto;

import java.util.List;

public class CreateOrderRequest {
    private List<OrderLineItem> items;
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
        private String bookIsbn;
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
