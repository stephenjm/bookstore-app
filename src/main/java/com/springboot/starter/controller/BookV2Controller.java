package com.springboot.starter.controller;

import com.springboot.starter.dto.BookV2Dto;
import com.springboot.starter.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v2/books")
public class BookV2Controller {

    private final InventoryService inventoryService;

    public BookV2Controller(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{isbn}")
    public ResponseEntity<BookV2Dto> getBook(@PathVariable String isbn) {
        return ResponseEntity.ok(inventoryService.getBookWithInventory(isbn));
    }
}
