CREATE DATABASE IF NOT EXISTS campuscart;
USE campuscart;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(150) NOT NULL,
    description TEXT,
    category_id INT NOT NULL,
    seller_id INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    item_condition VARCHAR(30) NOT NULL,
    status VARCHAR(20) DEFAULT 'Available',
    date_added TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(category_id),
    FOREIGN KEY (seller_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS purchases (
    purchase_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL UNIQUE,
    buyer_id INT NOT NULL,
    purchase_price DECIMAL(10,2) NOT NULL,
    purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(product_id),
    FOREIGN KEY (buyer_id) REFERENCES users(user_id)
);

INSERT IGNORE INTO categories(category_name) VALUES
('Textbooks'),
('Notes and Study Materials'),
('Scientific Calculators'),
('Lab Equipment'),
('Stationery'),
('Bags'),
('Other College Essentials');

CREATE OR REPLACE VIEW purchase_history AS
SELECT pu.purchase_id, u.user_id AS buyer_id, u.full_name AS buyer_name,
       p.product_name, pu.purchase_price, pu.purchase_date
FROM purchases pu
JOIN users u ON pu.buyer_id = u.user_id
JOIN products p ON pu.product_id = p.product_id;

CREATE OR REPLACE VIEW selling_history AS
SELECT pu.purchase_id, s.user_id AS seller_id, s.full_name AS seller_name,
       b.full_name AS buyer_name, p.product_name,
       pu.purchase_price, pu.purchase_date
FROM purchases pu
JOIN products p ON pu.product_id = p.product_id
JOIN users s ON p.seller_id = s.user_id
JOIN users b ON pu.buyer_id = b.user_id;
