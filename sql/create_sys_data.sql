-- 创建sys_data系统日志表
-- 用于记录用户操作和数据变更日志

-- 如果表已存在，先删除
DROP TABLE IF EXISTS sys_data;

-- 创建表结构
CREATE TABLE sys_data (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id INT COMMENT '操作用户ID',
    table_name VARCHAR(100) COMMENT '操作的表名',
    before_data TEXT COMMENT '修改前的数据',
    after_data TEXT COMMENT '修改后的数据',
    operation_type VARCHAR(50) COMMENT '操作类型',
    operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (user_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

-- 清空表数据（如果需要重新初始化）
TRUNCATE TABLE sys_data;
