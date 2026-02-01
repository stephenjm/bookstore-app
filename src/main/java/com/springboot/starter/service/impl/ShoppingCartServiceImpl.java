package com.springboot.starter.service.impl;

import com.springboot.starter.dto.CartItemDto;
import com.springboot.starter.dto.ShoppingCartDto;
import com.springboot.starter.exception.BadRequestException;
import com.springboot.starter.exception.NotFoundException;
import com.springboot.starter.model.Book;
import com.springboot.starter.model.CartItem;
import com.springboot.starter.model.ShoppingCart;
import com.springboot.starter.repository.BookRepository;
import com.springboot.starter.repository.ShoppingCartRepository;
import com.springboot.starter.service.ShoppingCartService;
import com.springboot.starter.util.AppConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.Map;
import java.util.function.Function;

@Service
@Transactional
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private final ShoppingCartRepository cartRepository;
    private final BookRepository bookRepository;

    public ShoppingCartServiceImpl(ShoppingCartRepository cartRepository, BookRepository bookRepository) {
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ShoppingCartDto getCart(Long userId) {
        ShoppingCart cart = cartRepository.findByUserId(userId)
            .orElseGet(() -> createNewCart(userId));
        return convertToDto(cart);
    }

    @Override
    public ShoppingCartDto addItem(Long userId, String bookIsbn, int quantity) {
        // Validate quantity
        if (quantity <= AppConstants.MIN_QUANTITY || quantity > AppConstants.MAX_QUANTITY) {
            throw new BadRequestException(
                String.format(AppConstants.INVALID_QUANTITY_RANGE, AppConstants.MIN_QUANTITY, AppConstants.MAX_QUANTITY)
            );
        }

        ShoppingCart cart = cartRepository.findByUserId(userId)
            .orElseGet(() -> createNewCart(userId));

        bookRepository.findById(bookIsbn)
            .orElseThrow(() -> new NotFoundException(String.format(AppConstants.BOOK_NOT_FOUND, bookIsbn)));

        CartItem existingItem = cart.getItems().stream()
            .filter(item -> item.getBookIsbn().equals(bookIsbn))
            .findFirst()
            .orElse(null);

        if (existingItem != null) {
            int newQuantity = existingItem.getQuantity() + quantity;
            if (newQuantity > AppConstants.MAX_QUANTITY) {
                throw new BadRequestException(
                    String.format(AppConstants.CART_ITEM_QUANTITY_EXCEEDED, AppConstants.MAX_QUANTITY)
                );
            }
            existingItem.setQuantity(newQuantity);
        } else {
            CartItem newItem = new CartItem(bookIsbn, quantity);
            newItem.setCart(cart);
            cart.getItems().add(newItem);
        }

        cart.setUpdatedAt(Instant.now());
        return convertToDto(cartRepository.save(cart));
    }

    @Override
    public ShoppingCartDto removeItem(Long userId, String bookIsbn) {
        ShoppingCart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new NotFoundException(AppConstants.CART_NOT_FOUND));

        cart.getItems().removeIf(item -> item.getBookIsbn().equals(bookIsbn));
        cart.setUpdatedAt(Instant.now());
        return convertToDto(cartRepository.save(cart));
    }

    @Override
    public ShoppingCartDto updateItemQuantity(Long userId, String bookIsbn, int quantity) {
        if (quantity <= AppConstants.MIN_QUANTITY) {
            return removeItem(userId, bookIsbn);
        }

        ShoppingCart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new NotFoundException(AppConstants.CART_NOT_FOUND));

        CartItem item = cart.getItems().stream()
            .filter(i -> i.getBookIsbn().equals(bookIsbn))
            .findFirst()
            .orElseThrow(() -> new NotFoundException(AppConstants.ITEM_NOT_IN_CART));

        item.setQuantity(quantity);
        cart.setUpdatedAt(Instant.now());
        return convertToDto(cartRepository.save(cart));
    }

    @Override
    public ShoppingCartDto clearCart(Long userId) {
        ShoppingCart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new NotFoundException(AppConstants.CART_NOT_FOUND));

        cart.getItems().clear();
        cart.setUpdatedAt(Instant.now());
        return convertToDto(cartRepository.save(cart));
    }

    private ShoppingCart createNewCart(Long userId) {
        ShoppingCart cart = new ShoppingCart(userId);
        return cartRepository.save(cart);
    }

    private ShoppingCartDto convertToDto(ShoppingCart cart) {
        // Batch fetch: collect all ISBNs and fetch books in ONE query
        Set<String> isbnList = cart.getItems().stream()
            .map(CartItem::getBookIsbn)
            .collect(Collectors.toSet());

        Map<String, Book> bookMap = bookRepository.findAllById(isbnList)
            .stream()
            .collect(Collectors.toMap(Book::getIsbn, Function.identity()));

        var items = cart.getItems().stream()
            .map(item -> {
                Book book = bookMap.getOrDefault(item.getBookIsbn(), new Book());
                return new CartItemDto(
                    item.getBookIsbn(),
                    book.getTitle() != null ? book.getTitle() : AppConstants.UNKNOWN_TITLE,
                    item.getQuantity(),
                    book.getPrice() != null ? book.getPrice() : AppConstants.DEFAULT_PRICE
                );
            })
            .collect(Collectors.toList());

        return new ShoppingCartDto(cart.getId(), items);
    }
}
