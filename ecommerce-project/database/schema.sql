-- ============================================================
-- E-Commerce Database Schema
-- Run this once to create the database structure by hand, OR
-- just start the Spring Boot app and let Hibernate create these
-- tables automatically (see application.properties: ddl-auto=update).
-- Either way, this file is useful to show the relational design.
-- ============================================================

CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

-- ---------- USERS ----------
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(100) NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,   -- BCrypt hash, never plain text
    role          VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER'  -- CUSTOMER or ADMIN
);

-- ---------- PRODUCTS ----------
CREATE TABLE IF NOT EXISTS products (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(150) NOT NULL,
    description    VARCHAR(1000),
    price          DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    category       VARCHAR(100),
    image_url      VARCHAR(300)
);

-- ---------- ORDERS ----------
-- Each order belongs to exactly one user (many-to-one)
CREATE TABLE IF NOT EXISTS orders (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'PLACED',
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ---------- ORDER ITEMS ----------
-- Join table resolving the many-to-many relationship between
-- orders and products, with extra columns (quantity, price at purchase).
CREATE TABLE IF NOT EXISTS order_items (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id          BIGINT NOT NULL,
    product_id        BIGINT NOT NULL,
    quantity          INT NOT NULL,
    price_at_purchase DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- ============================================================
-- Sample data
-- ============================================================

-- Admin password below is the bcrypt hash for "admin123"
INSERT INTO users (email, full_name, password_hash, role) VALUES
('admin@shop.com', 'Site Admin', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L4z6q6r0mM3q1DfvHkRxqOFvJI2K', 'ADMIN');

INSERT INTO products (name, description, price, stock_quantity, category, image_url) VALUES
('Wireless Mouse', 'Ergonomic wireless mouse with USB receiver', 19.99, 150, 'Electronics', 'https://via.placeholder.com/300?text=Wireless+Mouse'),
('Mechanical Keyboard', 'RGB backlit mechanical keyboard, blue switches', 59.99, 80, 'Electronics', 'https://via.placeholder.com/300?text=Mechanical+Keyboard'),
('Cotton T-Shirt', 'Soft 100% cotton crew-neck t-shirt', 12.50, 300, 'Clothing', 'https://via.placeholder.com/300?text=T-Shirt'),
('Running Shoes', 'Lightweight breathable running shoes', 45.00, 120, 'Footwear', 'https://via.placeholder.com/300?text=Running+Shoes'),
('Stainless Water Bottle', 'Insulated 750ml stainless steel bottle', 15.75, 200, 'Home', 'https://via.placeholder.com/300?text=Water+Bottle'),
('Desk Lamp', 'LED desk lamp with adjustable brightness', 22.00, 90, 'Home', 'https://via.placeholder.com/300?text=Desk+Lamp');

-- ============================================================
-- Example CRUD statements you can mention in an interview
-- ============================================================

-- CREATE
-- INSERT INTO products (name, description, price, stock_quantity, category, image_url)
-- VALUES ('New Product', 'Description', 29.99, 50, 'Category', 'url');

-- READ
-- SELECT * FROM products WHERE category = 'Electronics';
-- SELECT o.id, o.total_amount, o.status, u.full_name
-- FROM orders o JOIN users u ON o.user_id = u.id
-- WHERE u.id = 1
-- ORDER BY o.created_at DESC;

-- UPDATE
-- UPDATE products SET stock_quantity = stock_quantity - 1 WHERE id = 1;

-- DELETE
-- DELETE FROM products WHERE id = 6;
