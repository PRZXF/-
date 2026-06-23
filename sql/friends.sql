-- 好友表
-- 用于存储用户之间的好友关系
CREATE TABLE IF NOT EXISTS friends (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '好友关系ID，主键自增',
    user_id INT NOT NULL COMMENT '用户ID',
    friend_id INT NOT NULL COMMENT '好友ID',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '关系状态：pending-待确认，accepted-已接受，blocked-已拉黑',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (friend_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_friendship (user_id, friend_id),
    INDEX idx_user (user_id),
    INDEX idx_friend (friend_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友表';

-- 插入初始好友关系（管理员与所有用户建立好友关系）
INSERT INTO friends (user_id, friend_id, status) VALUES 
(1, 2, 'accepted'),
(1, 3, 'accepted'),
(1, 4, 'accepted'),
(1, 5, 'accepted'),
(2, 1, 'accepted'),
(3, 1, 'accepted'),
(4, 1, 'accepted'),
(5, 1, 'accepted');
