-- 添加用户状态字段到users表
USE office_shopping;

-- 添加status字段（使用存储过程检查字段是否存在）
DELIMITER $$
CREATE PROCEDURE AddStatusColumnIfNotExists()
BEGIN
    DECLARE colCount INT;
    SELECT COUNT(*) INTO colCount 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE table_schema = 'office_shopping' 
    AND table_name = 'users' 
    AND column_name = 'status';
    
    IF colCount = 0 THEN
        ALTER TABLE users 
        ADD COLUMN status VARCHAR(20) DEFAULT 'normal' COMMENT '用户状态：unverified(未审核), reviewing(审核中), abnormal(有异常), normal(正常)';
    END IF;
END$$
DELIMITER ;

-- 调用存储过程
CALL AddStatusColumnIfNotExists();

-- 删除临时存储过程
DROP PROCEDURE IF EXISTS AddStatusColumnIfNotExists;

-- 更新现有用户的状态：商家设为未审核，买家设为正常
UPDATE users SET status = 'unverified' WHERE role = 'seller' AND (status IS NULL OR status = '' OR status = 'normal');
UPDATE users SET status = 'normal' WHERE role = 'buyer' AND (status IS NULL OR status = '');
UPDATE users SET status = 'normal' WHERE role = 'admin' AND (status IS NULL OR status = '');

-- 验证更新结果
SELECT role, status, COUNT(*) as count FROM users GROUP BY role, status ORDER BY role, status;

-- 创建索引（可选）
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_role_status ON users(role, status);
