package com.springboot.starter.dto;

import java.math.BigDecimal;
import java.util.List;

public class ShoppingCartDto {
    private Long cartId;
    private List<CartItemDto> items;
    private int itemCount;
    private BigDecimal totalPrice;

    public ShoppingCartDto() {}

    public ShoppingCartDto(Long cartId, List<CartItemDto> items) {
        this.cartId = cartId;
        this.items = items;
        this.itemCount = items.size();
        this.totalPrice = items.stream()
            .map(CartItemDto::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getCartId() { return cartId; }
    public void setCartId(Long cartId) { this.cartId = cartId; }

    public List<CartItemDto> getItems() { return items; }
    public void setItems(List<CartItemDto> items) { this.items = items; }

    public int getItemCount() { return itemCount; }
    public void setItemCount(int itemCount) { this.itemCount = itemCount; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
}
