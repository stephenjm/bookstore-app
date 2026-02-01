package com.springboot.starter.service;

import com.springboot.starter.dto.BookV2Dto;

public interface InventoryService {
    BookV2Dto getBookWithInventory(String isbn);
    boolean isInStock(String isbn);
    void createInventoryForBook(String isbn, int initialQuantity);
    void decrementInventory(String isbn, int quantity);
    void incrementInventory(String isbn, int quantity);
}
