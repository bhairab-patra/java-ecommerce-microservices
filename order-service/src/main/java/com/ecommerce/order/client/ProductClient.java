package com.ecommerce.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Feign Client to communicate with Product Service via Eureka discovery.
 * The name "product-service" matches the spring.application.name of Product Service.
 */
@FeignClient(name = "product-service", fallback = ProductClientFallback.class)
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ProductResponse getProductById(@PathVariable("id") Long id);

    @PutMapping("/api/products/{id}/reduce-stock")
    ProductResponse reduceStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);

    @GetMapping("/api/products/{id}/stock")
    StockResponse checkStock(@PathVariable("id") Long id);

    // ─── Response DTOs (mirrors Product Service responses) ───
    record ProductResponse(
        Long id, String name, String description, BigDecimal price,
        String category, Integer stockQuantity, String imageUrl,
        LocalDateTime createdAt, LocalDateTime updatedAt
    ) {}

    record StockResponse(
        Long productId, String productName, Integer availableStock, boolean inStock
    ) {}
}
