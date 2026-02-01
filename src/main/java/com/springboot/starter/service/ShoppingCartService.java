package com.springboot.starter.service;

import com.springboot.starter.dto.ShoppingCartDto;

public interface ShoppingCartService {
    ShoppingCartDto getCart(Long userId);
    ShoppingCartDto addItem(Long userId, String bookIsbn, int quantity);
    ShoppingCartDto removeItem(Long userId, String bookIsbn);
    ShoppingCartDto updateItemQuantity(Long userId, String bookIsbn, int quantity);
    ShoppingCartDto clearCart(Long userId);
}
