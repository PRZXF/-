-- 用户收藏表
-- 用于存储用户对商品和店铺的收藏关系

CREATE TABLE IF NOT EXISTS favorites (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    user_id INT NOT NULL COMMENT '用户ID',
    product_id INT DEFAULT NULL COMMENT '商品ID（商品收藏时使用）',
    seller_id INT DEFAULT NULL COMMENT '店铺ID（店铺收藏时使用）',
    type VARCHAR(10) NOT NULL COMMENT '收藏类型：product（商品收藏）、shop（店铺收藏）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (seller_id) REFERENCES users(id),
    UNIQUE KEY uk_user_product (user_id, product_id),
    UNIQUE KEY uk_user_seller (user_id, seller_id),
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id),
    INDEX idx_seller_id (seller_id),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';
