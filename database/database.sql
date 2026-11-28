-- =====================================================================
-- Green Technology Marketplace - FRESH INSTALL schema
-- WARNING: this script drops and recreates the database.
-- If you already have data you want to keep, use upgrade_existing_db.sql
-- =====================================================================

DROP DATABASE IF EXISTS green_technology_marketplace;
CREATE DATABASE green_technology_marketplace
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE green_technology_marketplace;

-- ---------------------------------------------------------------------
-- Users (roles: admin, vendor, customer)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- Products (status: pending, approved, rejected)
-- ---------------------------------------------------------------------
CREATE TABLE products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(50),
    vendor_id INT NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    status VARCHAR(20) DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vendor_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Orders (status: pending, confirmed, shipped, delivered, cancelled)
-- ---------------------------------------------------------------------
CREATE TABLE orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'pending',
    payment_method VARCHAR(30) DEFAULT 'cod',
    shipping_address VARCHAR(255),
    FOREIGN KEY (customer_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- ---------------------------------------------------------------------
-- Reviews (one review per customer per product, vendor can respond)
-- ---------------------------------------------------------------------
CREATE TABLE reviews (
    id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    product_id INT NOT NULL,
    rating INT NOT NULL,
    comment TEXT,
    review_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    vendor_response TEXT,
    response_date TIMESTAMP NULL DEFAULT NULL,
    UNIQUE KEY uq_review (customer_id, product_id),
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Wishlist
-- ---------------------------------------------------------------------
CREATE TABLE wishlist (
    id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    product_id INT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_wishlist (customer_id, product_id),
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- System settings (managed from the Admin dashboard)
-- ---------------------------------------------------------------------
CREATE TABLE settings (
    id INT PRIMARY KEY AUTO_INCREMENT,
    setting_name VARCHAR(100) NOT NULL UNIQUE,
    setting_value VARCHAR(255)
);

INSERT INTO settings (setting_name, setting_value) VALUES
    ('site_name', 'Green Technology Marketplace'),
    ('tagline', 'Shop Smart. Live Green. Build a Better Future.'),
    ('support_email', 'support@greenmarketplace.com'),
    ('currency_symbol', '₹'),
    ('allow_registration', 'true'),
    ('auto_approve_products', 'false');

-- NOTE: the default admin account (admin@green.com / Admin@123) is created
-- automatically the first time the web application starts.
