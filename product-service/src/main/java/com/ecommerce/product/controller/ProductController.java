package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductDTO;
import com.ecommerce.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // ─── POST /api/products ───
    @PostMapping
    public ResponseEntity<ProductDTO.Response> createProduct(
            @Valid @RequestBody ProductDTO.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(request));
    }

    // ─── GET /api/products ───
    @GetMapping
    public ResponseEntity<List<ProductDTO.Response>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // ─── GET /api/products/{id} ───
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO.Response> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // ─── GET /api/products/category/{category} ───
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductDTO.Response>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.getProductsByCategory(category));
    }

    // ─── GET /api/products/search?keyword=xxx ───
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO.Response>> searchProducts(
            @RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }

    // ─── PUT /api/products/{id} ───
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO.Response> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductDTO.UpdateRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    // ─── DELETE /api/products/{id} ───
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully", "id", id.toString()));
    }

    // ─── PUT /api/products/{id}/reduce-stock?quantity=X ───
    @PutMapping("/{id}/reduce-stock")
    public ResponseEntity<ProductDTO.Response> reduceStock(
            @PathVariable Long id,
            @RequestParam int quantity) {
        return ResponseEntity.ok(productService.reduceStock(id, quantity));
    }

    // ─── GET /api/products/{id}/stock ───
    @GetMapping("/{id}/stock")
    public ResponseEntity<ProductDTO.StockResponse> checkStock(@PathVariable Long id) {
        return ResponseEntity.ok(productService.checkStock(id));
    }
}
