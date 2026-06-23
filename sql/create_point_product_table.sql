-- 积分商品表
CREATE TABLE IF NOT EXISTS point_products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    points INT NOT NULL, -- 兑换所需积分
    stock INT NOT NULL,
    tags VARCHAR(255), -- 商品标签，以逗号为分隔符
    category VARCHAR(50) DEFAULT 'other', -- 商品分类：digital, home, clothing, food, beauty, other
    seller_id INT NOT NULL, -- 商家ID（管理员或商家）
    status VARCHAR(20) DEFAULT 'on_shelf', -- 商品状态：on_shelf（上架）、off_shelf（下架）
    shelf_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, -- 上架时间
    unshelf_time TIMESTAMP NULL, -- 下架时间，NULL表示未下架
    image_path VARCHAR(500), -- 商品图片路径
    FOREIGN KEY (seller_id) REFERENCES users(id)
);

-- 为积分商品表创建索引
CREATE INDEX idx_point_products_category ON point_products(category);
CREATE INDEX idx_point_products_status ON point_products(status);
CREATE INDEX idx_point_products_seller_id ON point_products(seller_id);
