-- AI训练数据表
-- 用于记录用户纠正的AI识别结果，用于后续模型训练

CREATE TABLE IF NOT EXISTS ai_training_data (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '训练数据ID',
    image_path VARCHAR(500) NOT NULL COMMENT '图片路径',
    original_result VARCHAR(200) COMMENT '原始识别结果',
    correct_result VARCHAR(200) COMMENT '纠正后的正确结果',
    user_id INT COMMENT '提交用户ID',
    submit_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    is_used_for_training TINYINT(1) DEFAULT 0 COMMENT '是否已用于训练（0-否，1-是）',
    used_for_training_time DATETIME COMMENT '用于训练的时间',
    bbox_x DOUBLE COMMENT '边界框中心X（归一化）',
    bbox_y DOUBLE COMMENT '边界框中心Y（归一化）',
    bbox_width DOUBLE COMMENT '边界框宽度（归一化）',
    bbox_height DOUBLE COMMENT '边界框高度（归一化）',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态（pending-待审核，approved-已通过，rejected-已拒绝）',
    admin_note VARCHAR(500) COMMENT '管理员备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_is_used (is_used_for_training),
    INDEX idx_user (user_id),
    INDEX idx_submit_time (submit_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI训练数据表';

-- 插入一些测试数据（可选）
-- INSERT INTO ai_training_data (image_path, original_result, correct_result, user_id, submit_time, status)
-- VALUES
-- ('img/corrections/sample1.jpg', 'keyboard', '笔记本电脑', 1, NOW(), 'pending'),
-- ('img/corrections/sample2.jpg', 'laptop', 'MacBook Pro', 1, NOW(), 'approved'),
-- ('img/corrections/sample3.jpg', 'phone', 'iPhone 15', 2, NOW(), 'pending');
