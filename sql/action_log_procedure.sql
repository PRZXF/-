-- 操作日志存储过程
-- 用于记录所有用户对数据库的修改操作到sys_data表

USE office_shopping;

-- 删除已存在的存储过程
DROP PROCEDURE IF EXISTS add_action_log;

-- 创建存储过程：添加操作日志
DELIMITER //

CREATE PROCEDURE add_action_log(
    IN p_user_id INT,
    IN p_table_name VARCHAR(100),
    IN p_before_data TEXT,
    IN p_after_data TEXT,
    IN p_operation_type VARCHAR(50)
)
BEGIN
    -- 插入操作日志到sys_data表
    INSERT INTO sys_data (user_id, table_name, before_data, after_data, operation_type)
    VALUES (p_user_id, p_table_name, p_before_data, p_after_data, p_operation_type);
END //

DELIMITER ;
