package com.springboot.starter.service.impl;

import com.springboot.starter.dto.BookV2Dto;
import com.springboot.starter.exception.BadRequestException;
import com.springboot.starter.exception.NotFoundException;
import com.springboot.starter.model.Book;
import com.springboot.starter.model.Inventory;
import com.springboot.starter.repository.BookRepository;
import com.springboot.starter.repository.InventoryRepository;
import com.springboot.starter.service.InventoryService;
import com.springboot.starter.util.AppConstants;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final BookRepository bookRepository;

    public InventoryServiceImpl(InventoryRepository inventoryRepository, BookRepository bookRepository) {
        this.inventoryRepository = inventoryRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    @Cacheable(value = AppConstants.CACHE_INVENTORY, key = "#isbn", sync = true)
    @Transactional(readOnly = true)
    public BookV2Dto getBookWithInventory(String isbn) {
        Book book = bookRepository.findById(isbn)
            .orElseThrow(() -> new NotFoundException(String.format(AppConstants.BOOK_NOT_FOUND, isbn)));

        Inventory inventory = inventoryRepository.findByBookIsbn(isbn)
            .orElseThrow(() -> new NotFoundException(String.format(AppConstants.INVENTORY_NOT_FOUND, isbn)));

        return new BookV2Dto(
            book.getIsbn(),
            book.getTitle(),
            book.getAuthor(),
            book.getPublisher(),
            Objects.requireNonNullElse(book.getDescription(), AppConstants.DEFAULT_DESCRIPTION),
            Objects.requireNonNullElse(book.getCategory(), AppConstants.DEFAULT_CATEGORY),
            Objects.requireNonNullElse(book.getPrice(), AppConstants.DEFAULT_PRICE),
            inventory.getAvailable()
        );
    }

    @Override
    @Cacheable(value = AppConstants.CACHE_INVENTORY, key = "#isbn", sync = true)
    @Transactional(readOnly = true)
    public boolean isInStock(String isbn) {
        return inventoryRepository.findByBookIsbn(isbn)
            .map(inventory -> inventory.getAvailable() > 0)
            .orElse(false);
    }

    @Override
    @CacheEvict(value = AppConstants.CACHE_INVENTORY, key = "#isbn")
    public void createInventoryForBook(String isbn, int initialQuantity) {
        if (initialQuantity < AppConstants.MIN_INITIAL_INVENTORY) {
            throw new BadRequestException(
                String.format("Initial quantity must be at least %d", AppConstants.MIN_INITIAL_INVENTORY)
            );
        }

        if (inventoryRepository.findByBookIsbn(isbn).isPresent()) {
            throw new BadRequestException(AppConstants.INVENTORY_ALREADY_EXISTS);
        }

        Inventory inventory = new Inventory(isbn, initialQuantity);
        inventoryRepository.save(inventory);
    }

    @Override
    @CacheEvict(value = AppConstants.CACHE_INVENTORY, key = "#isbn")
    public void decrementInventory(String isbn, int quantity) {
        // Use pessimistic locking to prevent race conditions
        // Locks the row exclusively until transaction ends
        Inventory inventory = inventoryRepository.findByBookIsbnForUpdate(isbn)
            .orElseThrow(() -> new NotFoundException(String.format(AppConstants.INVENTORY_NOT_FOUND, isbn)));

        int available = inventory.getAvailable();
        if (available < quantity) {
            throw new BadRequestException(
                String.format(AppConstants.INSUFFICIENT_INVENTORY, isbn, available, quantity)
            );
        }

        // Use Math.max() as safeguard against negative inventory
        int newQuantity = Math.max(0, inventory.getQuantity() - quantity);
        inventory.setQuantity(newQuantity);
        inventoryRepository.save(inventory);
    }

    @Override
    @CacheEvict(value = AppConstants.CACHE_INVENTORY, key = "#isbn")
    public void incrementInventory(String isbn, int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException(AppConstants.QUANTITY_MUST_BE_POSITIVE);
        }

        Inventory inventory = inventoryRepository.findByBookIsbn(isbn)
            .orElseThrow(() -> new NotFoundException(String.format(AppConstants.INVENTORY_NOT_FOUND, isbn)));

        inventory.setQuantity(inventory.getQuantity() + quantity);
        inventoryRepository.save(inventory);
    }
}
