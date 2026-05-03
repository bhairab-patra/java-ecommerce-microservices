package com.ecommerce.order.controller;

import com.ecommerce.order.dto.OrderDTO;
import com.ecommerce.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ══════════════════════════════════════════════
    //  PLACE ORDER
    // ══════════════════════════════════════════════

    // ─── POST /api/orders/place ───
    @PostMapping("/place")
    public ResponseEntity<OrderDTO.OrderResponse> placeOrder(
            @Valid @RequestBody OrderDTO.PlaceOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrder(request));
    }

    // ══════════════════════════════════════════════
    //  VIEW ORDERS
    // ══════════════════════════════════════════════

    // ─── GET /api/orders/{orderId} ───
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDTO.OrderResponse> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    // ─── GET /api/orders/number/{orderNumber} ───
    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderDTO.OrderResponse> getOrderByNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(orderService.getOrderByNumber(orderNumber));
    }

    // ─── GET /api/orders/user/{userId} ───
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDTO.OrderSummary>> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    // ─── GET /api/orders (admin: all orders) ───
    @GetMapping
    public ResponseEntity<List<OrderDTO.OrderSummary>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // ─── PUT /api/orders/{orderId}/status?status=SHIPPED ───
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderDTO.OrderResponse> updateStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status));
    }
}
