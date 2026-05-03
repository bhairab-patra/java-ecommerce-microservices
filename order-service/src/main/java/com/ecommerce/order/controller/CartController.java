package com.ecommerce.order.controller;

import com.ecommerce.order.dto.OrderDTO;
import com.ecommerce.order.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // ─── POST /api/cart/add ───
    @PostMapping("/add")
    public ResponseEntity<OrderDTO.CartResponse> addToCart(
            @Valid @RequestBody OrderDTO.AddToCartRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.addToCart(request));
    }

    // ─── GET /api/cart/{userId} ───
    @GetMapping("/{userId}")
    public ResponseEntity<OrderDTO.CartResponse> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCartByUserId(userId));
    }

    // ─── PUT /api/cart/{userId}/items/{itemId}?quantity=X ───
    @PutMapping("/{userId}/items/{itemId}")
    public ResponseEntity<OrderDTO.CartResponse> updateCartItem(
            @PathVariable Long userId,
            @PathVariable Long itemId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(cartService.updateCartItem(userId, itemId, quantity));
    }

    // ─── DELETE /api/cart/{userId}/items/{itemId} ───
    @DeleteMapping("/{userId}/items/{itemId}")
    public ResponseEntity<OrderDTO.CartResponse> removeCartItem(
            @PathVariable Long userId,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeCartItem(userId, itemId));
    }

    // ─── DELETE /api/cart/{userId}/clear ───
    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<Map<String, String>> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok(Map.of("message", "Cart cleared successfully"));
    }
}
