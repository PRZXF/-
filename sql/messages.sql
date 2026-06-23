-- 消息表
-- 用于存储用户之间的消息对话
CREATE TABLE IF NOT EXISTS messages (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID，主键自增',
    sender_id INT NOT NULL COMMENT '发送者ID，关联用户表',
    receiver_id INT NOT NULL COMMENT '接收者ID，关联用户表',
    content TEXT COMMENT '消息内容',
    send_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    is_read TINYINT(1) DEFAULT 0 COMMENT '是否已读',
    message_type VARCHAR(20) DEFAULT 'text' COMMENT '消息类型：text-文本，image-图片，system-系统消息',
    image_path VARCHAR(500) COMMENT '图片路径（仅当message_type为image时有效）',
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_sender (sender_id),
    INDEX idx_receiver (receiver_id),
    INDEX idx_send_time (send_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- 创建会话视图，用于获取用户的对话列表
DROP VIEW IF EXISTS conversations;
CREATE VIEW conversations AS
SELECT 
    CASE WHEN m1.sender_id < m1.receiver_id THEN m1.sender_id ELSE m1.receiver_id END AS user1_id,
    CASE WHEN m1.sender_id < m1.receiver_id THEN m1.receiver_id ELSE m1.sender_id END AS user2_id,
    MAX(m1.send_time) AS last_message_time,
    COUNT(m1.id) AS message_count,
    SUM(CASE WHEN m1.is_read = 0 THEN 1 ELSE 0 END) AS unread_count
FROM messages m1
GROUP BY user1_id, user2_id;

-- 插入初始消息（管理员发送欢迎消息给现有用户）
-- 时间设置为用户创建时间（与用户表中的创建时间一致）
INSERT INTO messages (sender_id, receiver_id, content, send_time, is_read, message_type) VALUES 
(1, 2, '欢迎您加入易办购商家平台！\n\n作为商家，您可以：\n1. 发布和管理商品\n2. 处理订单和发货\n3. 查看销售报表\n4. 与买家沟通交流\n\n如有任何问题，请随时联系管理员。', '2024-01-15 09:00:00', 0, 'text'),
(1, 3, '欢迎您加入易办购商家平台！\n\n作为商家，您可以：\n1. 发布和管理商品\n2. 处理订单和发货\n3. 查看销售报表\n4. 与买家沟通交流\n\n如有任何问题，请随时联系管理员。', '2024-01-16 10:30:00', 0, 'text'),
(1, 4, '欢迎您加入易办购商家平台！\n\n作为商家，您可以：\n1. 发布和管理商品\n2. 处理订单和发货\n3. 查看销售报表\n4. 与买家沟通交流\n\n如有任何问题，请随时联系管理员。', '2024-01-17 14:00:00', 0, 'text'),
(1, 5, '欢迎您注册易办购！\n\n作为买家，您可以：\n1. 浏览和搜索商品\n2. 添加商品到购物车\n3. 下单购买商品\n4. 评价已购买商品\n5. 与商家沟通交流\n\n如有任何问题，请随时联系管理员。', '2024-01-18 16:45:00', 0, 'text');
