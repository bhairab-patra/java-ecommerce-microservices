package com.ecommerce.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalDateTime;

/**
 * Feign Client to communicate with User Service via Eureka discovery.
 */
@FeignClient(name = "user-service", fallback = UserClientFallback.class)
public interface UserClient {

    @GetMapping("/api/users/{id}")
    UserResponse getUserById(@PathVariable("id") Long id);

    // ─── Response DTO (mirrors User Service response) ───
    record UserResponse(
        Long id, String firstName, String lastName, String email,
        String phone, String addressLine, String city, String state,
        String zipCode, String country, String role, LocalDateTime createdAt
    ) {}
}
