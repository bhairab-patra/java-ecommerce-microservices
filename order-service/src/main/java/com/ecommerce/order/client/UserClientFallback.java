package com.ecommerce.order.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class UserClientFallback implements UserClient {

    private static final Logger log = LoggerFactory.getLogger(UserClientFallback.class);

    @Override
    public UserResponse getUserById(Long id) {
        log.error("FALLBACK: User Service unavailable. Cannot fetch user ID: {}", id);
        throw new RuntimeException("User Service is currently unavailable. Please try again later.");
    }
}
