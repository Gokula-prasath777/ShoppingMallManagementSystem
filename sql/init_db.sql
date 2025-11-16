-- init_db.sql
-- Creates the shopping_mall database and required tables.
-- Run this file in MySQL Workbench or via the mysql CLI if you prefer manual setup.

CREATE DATABASE IF NOT EXISTS shopping_mall;
USE shopping_mall;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) UNIQUE,
  password VARCHAR(50)
);

-- Insert default admin if not exists
INSERT INTO users (username, password)
SELECT 'admin','admin123' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='admin');

CREATE TABLE IF NOT EXISTS shops (
  shop_id INT AUTO_INCREMENT PRIMARY KEY,
  shop_name VARCHAR(100),
  owner_name VARCHAR(100),
  contact_number VARCHAR(15)
);

CREATE TABLE IF NOT EXISTS products (
  product_id INT AUTO_INCREMENT PRIMARY KEY,
  product_name VARCHAR(100),
  price DECIMAL(10,2),
  quantity INT,
  shop_id INT,
  FOREIGN KEY (shop_id) REFERENCES shops(shop_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS bills (
  bill_id INT AUTO_INCREMENT PRIMARY KEY,
  customer_name VARCHAR(100),
  total_amount DECIMAL(10,2),
  bill_date DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Add indexes for better performance
CREATE INDEX idx_username ON users(username);
CREATE INDEX idx_shop_name ON shops(shop_name);
CREATE INDEX idx_product_name ON products(product_name);
CREATE INDEX idx_bill_date ON bills(bill_date);

-- End of init script
