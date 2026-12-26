package com.ecommerce.config;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Fills an empty catalog with starter products. Does nothing once any product exists. */
@Component
public class ProductSeeder implements CommandLineRunner {

    private final ProductRepository products;

    public ProductSeeder(ProductRepository products) {
        this.products = products;
    }

    @Override
    public void run(String... args) {
        if (products.count() > 0) return;

        products.saveAll(List.of(
                product("Laptop", "15-inch laptop for work and study", "699.00", 25, "Electronics", "laptop"),
                product("Smartphone", "6.5-inch smartphone with dual camera", "399.00", 60, "Electronics", "smartphone"),
                product("Headphones", "Over-ear headphones with padded cushions", "49.99", 100, "Electronics", "headphones"),
                product("Smart Watch", "Fitness tracking and notifications on your wrist", "129.00", 75, "Electronics", "smart-watch"),
                product("DSLR Camera", "Digital SLR camera with kit lens", "549.00", 15, "Electronics", "camera"),
                product("Bluetooth Speaker", "Portable wireless speaker", "34.99", 90, "Electronics", "bluetooth"),
                product("Wireless Mouse", "Ergonomic wireless mouse with USB receiver", "19.99", 150, "Electronics", "mouse"),
                product("T-Shirt", "Soft 100% cotton crew-neck t-shirt", "12.50", 300, "Clothing", "t-shirt"),
                product("Running Shoes", "Lightweight breathable running shoes", "45.00", 120, "Footwear", "running-shoes"),
                product("Backpack", "Everyday backpack with laptop sleeve", "39.00", 80, "Accessories", "backpack")
        ));
    }

    private static Product product(String name, String description, String price, int stock, String category, String image) {
        return new Product(name, description, new BigDecimal(price), stock, category, "image/" + image + ".jpg");
    }
}
