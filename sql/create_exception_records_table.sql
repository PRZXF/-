-- 创建异常记录表
USE office_shopping;

-- 创建异常记录表
CREATE TABLE IF NOT EXISTS exception_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    exception_type VARCHAR(100) NOT NULL COMMENT '异常类型（中文）',
    exception_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '异常时间',
    buyer_id INT COMMENT '异常相关买家ID',
    product_id INT COMMENT '异常相关商品ID',
    seller_id INT COMMENT '异常相关商家ID',
    order_id INT COMMENT '异常相关订单ID',
    exception_reason TEXT COMMENT '异常原因（中文，可很长）',
    FOREIGN KEY (buyer_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (seller_id) REFERENCES users(id),
    FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- 添加索引
CREATE INDEX idx_exception_type ON exception_records(exception_type);
CREATE INDEX idx_exception_time ON exception_records(exception_time);
CREATE INDEX idx_buyer_id ON exception_records(buyer_id);
CREATE INDEX idx_order_id ON exception_records(order_id);
