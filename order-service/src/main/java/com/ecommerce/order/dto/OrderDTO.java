package com.ecommerce.order.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDTO {

    // ══════════════════════════════════════════════
    //  CART DTOs
    // ══════════════════════════════════════════════

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AddToCartRequest {
        @NotNull(message = "User ID is required")
        private Long userId;

        @NotNull(message = "Product ID is required")
        private Long productId;

        @NotNull @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UpdateCartItemRequest {
        @NotNull @Min(value = 1) private Integer quantity;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CartResponse {
        private Long cartId;
        private Long userId;
        private List<CartItemResponse> items;
        private BigDecimal totalAmount;
        private int totalItems;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CartItemResponse {
        private Long itemId;
        private Long productId;
        private String productName;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal totalPrice;
    }

    // ══════════════════════════════════════════════
    //  ORDER DTOs
    // ══════════════════════════════════════════════

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PlaceOrderRequest {
        @NotNull(message = "User ID is required")
        private Long userId;

        private String paymentMethod;  // e.g., "CREDIT_CARD", "UPI", "COD"

        // Optional: override shipping address
        private String shippingAddress;
        private String shippingCity;
        private String shippingState;
        private String shippingZipCode;
        private String shippingCountry;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderResponse {
        private Long orderId;
        private String orderNumber;
        private Long userId;
        private String customerName;
        private String customerEmail;
        private ShippingInfo shippingInfo;
        private List<OrderItemResponse> items;
        private BigDecimal totalAmount;
        private String status;
        private String paymentMethod;
        private LocalDateTime orderDate;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderItemResponse {
        private Long productId;
        private String productName;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal totalPrice;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ShippingInfo {
        private String name;
        private String address;
        private String city;
        private String state;
        private String zipCode;
        private String country;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderSummary {
        private Long orderId;
        private String orderNumber;
        private BigDecimal totalAmount;
        private String status;
        private int totalItems;
        private LocalDateTime orderDate;
    }
}
