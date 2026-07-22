package com.ecommerce.controller;

import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final SessionService sessionService;

    public ProductController(ProductRepository productRepository, UserRepository userRepository, SessionService sessionService) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.sessionService = sessionService;
    }

    // ---- Public endpoints: anyone can browse the catalog ----

    @GetMapping
    public List<Product> getAllProducts(@RequestParam(required = false) String category,
                                         @RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return productRepository.findByNameContainingIgnoreCase(search);
        }
        if (category != null && !category.isBlank()) {
            return productRepository.findByCategoryIgnoreCase(category);
        }
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ---- Admin-only endpoints: create / update / delete ----

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestHeader("Authorization") String token,
                                            @Valid @RequestBody Product product) {
        if (!isAdmin(token)) return forbidden();
        Product saved = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@RequestHeader("Authorization") String token,
                                            @PathVariable Long id,
                                            @Valid @RequestBody Product updated) {
        if (!isAdmin(token)) return forbidden();
        return productRepository.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setDescription(updated.getDescription());
            existing.setPrice(updated.getPrice());
            existing.setStockQuantity(updated.getStockQuantity());
            existing.setCategory(updated.getCategory());
            existing.setImageUrl(updated.getImageUrl());
            return ResponseEntity.ok(productRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@RequestHeader("Authorization") String token, @PathVariable Long id) {
        if (!isAdmin(token)) return forbidden();
        if (!productRepository.existsById(id)) return ResponseEntity.notFound().build();
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(String token) {
        Long userId = sessionService.getUserId(token);
        if (userId == null) return false;
        User user = userRepository.findById(userId).orElse(null);
        return user != null && "ADMIN".equals(user.getRole());
    }

    private ResponseEntity<?> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Admin access required");
    }
}
