-- 修改语句结束符，防止存储过程内分号提前截断
DELIMITER //

-- 差评评价日志存储过程
-- 当用户提交差评（评分≤2分）时，自动记录到sys_data表
CREATE PROCEDURE add_goods_evaluate_log(
    IN p_user_id INT,
    IN p_goods_id INT,
    IN p_order_id VARCHAR(32),
    IN p_score TINYINT,
    IN p_content TEXT
)
BEGIN
    -- 判断差评：分数≤2分才记录日志
    IF p_score <= 2 THEN
        -- 拼接差评详情字符串
        SET @detail = CONCAT(
            '商品ID：', p_goods_id,
            '，订单号：', p_order_id,
            '，评分：', p_score,
            '，评价内容：', p_content
        );

        -- 插入sys_data表
        INSERT INTO sys_data (
            user_id,
            table_name,
            before_data,
            after_data,
            operation_type
        ) VALUES (
            p_user_id,
            'reviews',
            '',
            @detail,
            '差评评价'
        );
    END IF;
END //

-- 恢复默认结束符
DELIMITER ;
