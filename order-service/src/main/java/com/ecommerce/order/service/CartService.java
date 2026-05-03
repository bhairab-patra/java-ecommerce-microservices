package com.ecommerce.order.service;

import com.ecommerce.order.client.ProductClient;
import com.ecommerce.order.dto.OrderDTO;
import com.ecommerce.order.entity.Cart;
import com.ecommerce.order.entity.CartItem;
import com.ecommerce.order.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);
    private final CartRepository cartRepository;
    private final ProductClient productClient;

    // ─── Add Item to Cart ───
    @Transactional
    public OrderDTO.CartResponse addToCart(OrderDTO.AddToCartRequest request) {
        log.info("Adding product {} to cart for user {}", request.getProductId(), request.getUserId());

        // 1. Fetch product details from Product Service via Feign
        ProductClient.ProductResponse product = productClient.getProductById(request.getProductId());

        // 2. Check stock availability
        if (product.stockQuantity() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " + product.stockQuantity());
        }

        // 3. Get or create cart for user
        Cart cart = cartRepository.findByUserId(request.getUserId())
                .orElseGet(() -> {
                    Cart newCart = Cart.builder().userId(request.getUserId()).build();
                    return cartRepository.save(newCart);
                });

        // 4. Check if product already in cart → update quantity
        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.getProductId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
        } else {
            CartItem newItem = CartItem.builder()
                    .productId(product.id())
                    .productName(product.name())
                    .unitPrice(product.price())
                    .quantity(request.getQuantity())
                    .build();
            cart.addItem(newItem);
        }

        Cart saved = cartRepository.save(cart);
        return mapToCartResponse(saved);
    }

    // ─── Get Cart by User ID ───
    public OrderDTO.CartResponse getCartByUserId(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user ID: " + userId));
        return mapToCartResponse(cart);
    }

    // ─── Update Cart Item Quantity ───
    @Transactional
    public OrderDTO.CartResponse updateCartItem(Long userId, Long itemId, int quantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user ID: " + userId));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found: " + itemId));

        item.setQuantity(quantity);
        return mapToCartResponse(cartRepository.save(cart));
    }

    // ─── Remove Item from Cart ───
    @Transactional
    public OrderDTO.CartResponse removeCartItem(Long userId, Long itemId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user ID: " + userId));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found: " + itemId));

        cart.removeItem(item);
        return mapToCartResponse(cartRepository.save(cart));
    }

    // ─── Clear Cart ───
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user ID: " + userId));
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    // ─── Mapper ───
    private OrderDTO.CartResponse mapToCartResponse(Cart cart) {
        var items = cart.getItems().stream()
                .map(item -> OrderDTO.CartItemResponse.builder()
                        .itemId(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .unitPrice(item.getUnitPrice())
                        .quantity(item.getQuantity())
                        .totalPrice(item.getTotalPrice())
                        .build())
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(OrderDTO.CartItemResponse::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return OrderDTO.CartResponse.builder()
                .cartId(cart.getId())
                .userId(cart.getUserId())
                .items(items)
                .totalAmount(total)
                .totalItems(items.size())
                .build();
    }
}
