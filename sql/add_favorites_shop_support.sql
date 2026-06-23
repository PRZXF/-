-- 添加店铺收藏支持
-- 修改收藏表结构，支持商品收藏和店铺收藏两种类型

USE office_shopping;

-- 如果收藏表已存在，先删除
DROP TABLE IF EXISTS favorites;

-- 创建支持店铺收藏的收藏表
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表（支持商品收藏和店铺收藏）';

-- 插入示例数据
-- 买家1收藏商品1
INSERT INTO favorites (user_id, product_id, type) VALUES (3, 1, 'product');

-- 买家1收藏商品2
INSERT INTO favorites (user_id, product_id, type) VALUES (3, 2, 'product');

-- 买家1收藏店铺（卖家1）
INSERT INTO favorites (user_id, seller_id, type) VALUES (3, 2, 'shop');

SELECT '收藏表创建成功并插入示例数据' AS result;