package com.shop.backend.controller;

import com.shop.backend.model.Product;
import com.shop.backend.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductRepository repo;

    public ProductController(ProductRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return repo.findAll();
    }

    @PostMapping("/products")
    public Product addProduct(@RequestBody Product product) {
        return repo.save(product);
    }

    @PostMapping("/orders/{productId}")
    public ResponseEntity<String> placeOrder(@PathVariable Long productId, @RequestParam int quantity) {
        return repo.findById(productId).map(product -> {
            if (quantity <= 0 || product.getStock() < quantity) {
                return ResponseEntity.badRequest().body("Invalid quantity or out of stock");
            }
            product.setStock(product.getStock() - quantity);
            repo.save(product);
            return ResponseEntity.ok("Order placed! Total: ₹" + (product.getPrice() * quantity));
        }).orElse(ResponseEntity.notFound().build());
    }
}