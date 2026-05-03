package com.ecommerce.order.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Fallback implementation for ProductClient when Product Service is unavailable.
 */
@Component
public class ProductClientFallback implements ProductClient {

    private static final Logger log = LoggerFactory.getLogger(ProductClientFallback.class);

    @Override
    public ProductResponse getProductById(Long id) {
        log.error("FALLBACK: Product Service unavailable. Cannot fetch product ID: {}", id);
        throw new RuntimeException("Product Service is currently unavailable. Please try again later.");
    }

    @Override
    public ProductResponse reduceStock(Long id, int quantity) {
        log.error("FALLBACK: Product Service unavailable. Cannot reduce stock for product ID: {}", id);
        throw new RuntimeException("Product Service is currently unavailable. Cannot process stock update.");
    }

    @Override
    public StockResponse checkStock(Long id) {
        log.error("FALLBACK: Product Service unavailable. Cannot check stock for product ID: {}", id);
        throw new RuntimeException("Product Service is currently unavailable. Cannot check stock.");
    }
}
