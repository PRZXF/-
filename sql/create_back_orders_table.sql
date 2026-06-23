-- 创建追货记录表
USE office_shopping;

-- 创建追货记录表（如果不存在）
CREATE TABLE IF NOT EXISTS back_orders (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '追货记录ID',
    buyer_id INT NOT NULL COMMENT '买家用户ID',
    product_id INT NOT NULL COMMENT '商品ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending(待处理), notified(已通知), completed(已完成), cancelled(已取消)',
    INDEX idx_buyer_id (buyer_id),
    INDEX idx_product_id (product_id),
    INDEX idx_status (status),
    UNIQUE KEY uk_buyer_product_pending (buyer_id, product_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='追货记录表';
