-- =====================================================================
-- Upgrade an EXISTING database created with the old (first) version of
-- database.sql, WITHOUT losing data. Run once.
-- If you do not care about the old data, just run database.sql instead.
-- =====================================================================

USE green_technology_marketplace;

ALTER TABLE users
    ADD COLUMN phone VARCHAR(20),
    ADD COLUMN address VARCHAR(255),
    ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE products
    ADD COLUMN stock INT NOT NULL DEFAULT 50,
    ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE orders
    ADD COLUMN payment_method VARCHAR(30) DEFAULT 'cod',
    ADD COLUMN shipping_address VARCHAR(255);

ALTER TABLE reviews
    ADD COLUMN vendor_response TEXT,
    ADD COLUMN response_date TIMESTAMP NULL DEFAULT NULL;

-- Remove duplicate reviews first if you have any, then enable the rule:
-- ALTER TABLE reviews ADD UNIQUE KEY uq_review (customer_id, product_id);

CREATE TABLE IF NOT EXISTS wishlist (
    id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    product_id INT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_wishlist (customer_id, product_id),
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

ALTER TABLE settings ADD UNIQUE KEY uq_setting_name (setting_name);

INSERT IGNORE INTO settings (setting_name, setting_value) VALUES
    ('site_name', 'Green Technology Marketplace'),
    ('tagline', 'Shop Smart. Live Green. Build a Better Future.'),
    ('support_email', 'support@greenmarketplace.com'),
    ('currency_symbol', '₹'),
    ('allow_registration', 'true'),
    ('auto_approve_products', 'false');

-- Old passwords were stored as plain text. They still work: the app
-- upgrades each one to a secure hash automatically the next time that
-- user logs in.
