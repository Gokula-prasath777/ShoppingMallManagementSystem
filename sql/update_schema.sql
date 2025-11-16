-- Update schema to fix shop owner reports

-- Create shop_owners table if not exists
CREATE TABLE IF NOT EXISTS shop_owners (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(15)
);

-- Add foreign key to shops table
ALTER TABLE shops
ADD COLUMN shop_owner_id INT,
ADD COLUMN description TEXT,
ADD FOREIGN KEY (shop_owner_id) REFERENCES shop_owners(user_id);

-- Add shop_id to bills table
ALTER TABLE bills
ADD COLUMN shop_id INT,
ADD FOREIGN KEY (shop_id) REFERENCES shops(shop_id);

-- Add bill_items table for detailed bill tracking
CREATE TABLE IF NOT EXISTS bill_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT,
    product_id INT,
    quantity INT,
    price_per_unit DECIMAL(10,2),
    total_price DECIMAL(10,2),
    FOREIGN KEY (bill_id) REFERENCES bills(bill_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Add indexes for performance
CREATE INDEX idx_shop_owner ON shops(shop_owner_id);
CREATE INDEX idx_bill_shop ON bills(shop_id);
CREATE INDEX idx_bill_items ON bill_items(bill_id, product_id);