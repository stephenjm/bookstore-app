package com.springboot.starter.controller;

import com.springboot.starter.dto.ShoppingCartDto;
import com.springboot.starter.service.ShoppingCartService;
import com.springboot.starter.util.AuthenticationHelper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/shopping-cart")
public class ShoppingCartV2Controller {

    private final ShoppingCartService cartService;
    private final AuthenticationHelper authenticationHelper;

    public ShoppingCartV2Controller(ShoppingCartService cartService, AuthenticationHelper authenticationHelper) {
        this.cartService = cartService;
        this.authenticationHelper = authenticationHelper;
    }

    @GetMapping
    public ResponseEntity<ShoppingCartDto> getCart(Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @PostMapping("/items")
    public ResponseEntity<ShoppingCartDto> addItem(
            @RequestParam String bookIsbn,
            @RequestParam(defaultValue = "1") int quantity,
            Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);
        return ResponseEntity.ok(cartService.addItem(userId, bookIsbn, quantity));
    }

    @DeleteMapping("/items/{bookIsbn}")
    public ResponseEntity<ShoppingCartDto> removeItem(
            @PathVariable String bookIsbn,
            Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);
        return ResponseEntity.ok(cartService.removeItem(userId, bookIsbn));
    }

    @PutMapping("/items/{bookIsbn}")
    public ResponseEntity<ShoppingCartDto> updateQuantity(
            @PathVariable String bookIsbn,
            @RequestParam int quantity,
            Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);
        return ResponseEntity.ok(cartService.updateItemQuantity(userId, bookIsbn, quantity));
    }

    @DeleteMapping
    public ResponseEntity<ShoppingCartDto> clearCart(Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);
        return ResponseEntity.ok(cartService.clearCart(userId));
    }
}
