-- ==============================================
-- sys_data表触发器 - 自动记录数据库操作日志
-- ==============================================

-- ------------------------------
-- users表触发器
-- ------------------------------

-- 用户注册（INSERT）
DELIMITER //
CREATE TRIGGER tr_users_after_insert
AFTER INSERT ON users
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.id,
        'users',
        '无',
        CONCAT('id:', NEW.id, ',username:', NEW.username, ',role:', NEW.role, ',name:', NEW.name, ',status:', NEW.status),
        '注册'
    );
END //
DELIMITER ;

-- 用户信息修改（UPDATE）
DELIMITER //
CREATE TRIGGER tr_users_after_update
AFTER UPDATE ON users
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.id,
        'users',
        CONCAT('id:', OLD.id, ',username:', OLD.username, ',role:', OLD.role, ',name:', OLD.name, ',status:', OLD.status),
        CONCAT('id:', NEW.id, ',username:', NEW.username, ',role:', NEW.role, ',name:', NEW.name, ',status:', NEW.status),
        '修改'
    );
END //
DELIMITER ;

-- ------------------------------
-- products表触发器
-- ------------------------------

-- 商品添加（INSERT）
DELIMITER //
CREATE TRIGGER tr_products_after_insert
AFTER INSERT ON products
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.seller_id,
        'products',
        '无',
        CONCAT('id:', NEW.id, ',name:', NEW.name, ',price:', NEW.price, ',status:', NEW.status, ',seller_id:', NEW.seller_id),
        '添加'
    );
END //
DELIMITER ;

-- 商品修改（UPDATE）
DELIMITER //
CREATE TRIGGER tr_products_after_update
AFTER UPDATE ON products
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.seller_id,
        'products',
        CONCAT('id:', OLD.id, ',name:', OLD.name, ',price:', OLD.price, ',status:', OLD.status),
        CONCAT('id:', NEW.id, ',name:', NEW.name, ',price:', NEW.price, ',status:', NEW.status),
        '修改'
    );
END //
DELIMITER ;

-- ------------------------------
-- orders表触发器
-- ------------------------------

-- 订单添加（INSERT）
DELIMITER //
CREATE TRIGGER tr_orders_after_insert
AFTER INSERT ON orders
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.buyer_id,
        'orders',
        '无',
        CONCAT('id:', NEW.id, ',buyer_id:', NEW.buyer_id, ',total_amount:', NEW.total_amount, ',status:', NEW.status),
        '添加'
    );
END //
DELIMITER ;

-- 订单修改（UPDATE）
DELIMITER //
CREATE TRIGGER tr_orders_after_update
AFTER UPDATE ON orders
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.buyer_id,
        'orders',
        CONCAT('id:', OLD.id, ',status:', OLD.status, ',total_amount:', OLD.total_amount),
        CONCAT('id:', NEW.id, ',status:', NEW.status, ',total_amount:', NEW.total_amount),
        '修改'
    );
END //
DELIMITER ;

-- ------------------------------
-- exception_records表触发器
-- ------------------------------

-- 异常记录添加（INSERT）
DELIMITER //
CREATE TRIGGER tr_exception_records_after_insert
AFTER INSERT ON exception_records
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.seller_id,
        'exception_records',
        '无',
        CONCAT('id:', NEW.id, ',exception_type:', NEW.exception_type, ',seller_id:', NEW.seller_id),
        '添加'
    );
END //
DELIMITER ;

-- ------------------------------
-- favorites表触发器
-- ------------------------------

-- 收藏添加（INSERT）
DELIMITER //
CREATE TRIGGER tr_favorites_after_insert
AFTER INSERT ON favorites
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.user_id,
        'favorites',
        '无',
        CONCAT('user_id:', NEW.user_id, ',product_id:', NEW.product_id),
        '添加'
    );
END //
DELIMITER ;

-- ------------------------------
-- addresses表触发器
-- ------------------------------

-- 地址添加（INSERT）
DELIMITER //
CREATE TRIGGER tr_addresses_after_insert
AFTER INSERT ON addresses
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.user_id,
        'addresses',
        '无',
        CONCAT('id:', NEW.id, ',user_id:', NEW.user_id, ',province:', NEW.province, ',city:', NEW.city, ',district:', NEW.district, ',detail_address:', NEW.detail_address),
        '添加'
    );
END //
DELIMITER ;

-- 地址修改（UPDATE）
DELIMITER //
CREATE TRIGGER tr_addresses_after_update
AFTER UPDATE ON addresses
FOR EACH ROW
BEGIN
    INSERT INTO sys_data (
        user_id,
        table_name,
        before_data,
        after_data,
        operation_type
    ) VALUES (
        NEW.user_id,
        'addresses',
        CONCAT('province:', OLD.province, ',city:', OLD.city, ',district:', OLD.district, ',detail_address:', OLD.detail_address),
        CONCAT('province:', NEW.province, ',city:', NEW.city, ',district:', NEW.district, ',detail_address:', NEW.detail_address),
        '修改'
    );
END //
DELIMITER ;
