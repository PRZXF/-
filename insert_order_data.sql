-- 办公用品购物系统 - 订单测试数据
USE office_shopping;

-- 插入已完成的订单数据
-- 买家ID: 5 (buyer1)
-- 卖家ID: 2, 3, 4 (seller1, seller2, seller3)

-- 2025年12月订单
INSERT INTO orders (buyer_id, seller_id, total_amount, order_date, status) VALUES
(5, 2, 58.70, '2025-12-01 10:30:00', 'completed'),
(5, 3, 159.60, '2025-12-05 14:20:00', 'completed'),
(5, 4, 9048.90, '2025-12-10 09:15:00', 'completed'),
(5, 2, 125.80, '2025-12-15 16:45:00', 'completed'),
(5, 3, 89.70, '2025-12-20 11:30:00', 'completed'),
(5, 2, 199.80, '2025-12-25 15:00:00', 'completed'),
(5, 4, 13048.90, '2025-12-30 10:00:00', 'completed');

-- 2026年1月订单
INSERT INTO orders (buyer_id, seller_id, total_amount, order_date, status) VALUES
(5, 2, 75.60, '2026-01-03 09:30:00', 'completed'),
(5, 3, 234.50, '2026-01-08 14:10:00', 'completed'),
(5, 2, 156.90, '2026-01-12 11:20:00', 'completed'),
(5, 4, 6049.90, '2026-01-18 16:00:00', 'completed'),
(5, 3, 98.80, '2026-01-22 10:45:00', 'completed'),
(5, 2, 145.70, '2026-01-28 15:30:00', 'completed');

-- 2026年2月订单
INSERT INTO orders (buyer_id, seller_id, total_amount, order_date, status) VALUES
(5, 2, 67.80, '2026-02-02 09:15:00', 'completed'),
(5, 4, 9599.00, '2026-02-06 14:30:00', 'completed'),
(5, 3, 178.90, '2026-02-10 11:00:00', 'completed'),
(5, 2, 234.50, '2026-02-15 16:20:00', 'completed'),
(5, 3, 89.90, '2026-02-20 10:00:00', 'completed'),
(5, 2, 112.30, '2026-02-25 15:45:00', 'completed');

-- 2026年3月订单
INSERT INTO orders (buyer_id, seller_id, total_amount, order_date, status) VALUES
(5, 2, 156.80, '2026-03-01 09:00:00', 'completed'),
(5, 3, 267.50, '2026-03-05 14:15:00', 'completed'),
(5, 4, 12099.00, '2026-03-10 11:30:00', 'completed'),
(5, 2, 89.60, '2026-03-15 16:00:00', 'completed'),
(5, 3, 198.70, '2026-03-20 10:20:00', 'completed'),
(5, 2, 245.90, '2026-03-25 15:10:00', 'completed'),
(5, 4, 699.00, '2026-03-30 09:45:00', 'completed');

-- 2026年4月订单
INSERT INTO orders (buyer_id, seller_id, total_amount, order_date, status) VALUES
(5, 2, 78.90, '2026-04-02 14:00:00', 'completed'),
(5, 3, 145.60, '2026-04-06 10:30:00', 'completed'),
(5, 2, 212.80, '2026-04-10 15:20:00', 'completed'),
(5, 4, 8599.00, '2026-04-15 11:00:00', 'completed'),
(5, 3, 167.40, '2026-04-20 16:45:00', 'completed'),
(5, 2, 98.70, '2026-04-25 10:15:00', 'completed');

-- 2026年5月订单
INSERT INTO orders (buyer_id, seller_id, total_amount, order_date, status) VALUES
(5, 2, 134.50, '2026-05-01 09:30:00', 'completed'),
(5, 3, 278.90, '2026-05-05 14:00:00', 'completed'),
(5, 4, 11049.00, '2026-05-10 11:20:00', 'completed'),
(5, 2, 156.70, '2026-05-15 16:30:00', 'completed'),
(5, 3, 89.50, '2026-05-20 10:00:00', 'completed'),
(5, 2, 234.80, '2026-05-25 15:45:00', 'completed'),
(5, 4, 749.90, '2026-05-30 09:15:00', 'completed');

-- 2026年6月订单
INSERT INTO orders (buyer_id, seller_id, total_amount, order_date, status) VALUES
(5, 2, 89.60, '2026-06-01 14:20:00', 'completed'),
(5, 3, 178.50, '2026-06-03 10:00:00', 'completed'),
(5, 2, 123.40, '2026-06-05 15:30:00', 'completed');

-- 插入订单详情数据
-- 获取最近插入的订单ID
SET @order_id = 1;

-- 订单1: 58.70元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(1, 1, 5, 5.00),   -- 笔记本 x5
(1, 2, 3, 10.00),  -- 钢笔 x3
(1, 3, 2, 3.00);   -- 文件夹 x2

-- 订单2: 159.60元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(2, 24, 2, 29.90), -- 档案盒 x2
(2, 28, 3, 15.90), -- A5笔记本 x3
(2, 37, 4, 12.90); -- 收据 x4

-- 订单3: 9048.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(3, 25, 1, 8999.00), -- M5芯片笔记本电脑
(3, 39, 1, 49.90);   -- 游戏鼠标

-- 订单4: 125.80元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(4, 27, 10, 5.90),  -- L型文件夹 x10
(4, 34, 5, 12.90);  -- 中性笔 x5

-- 订单5: 89.70元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(5, 28, 2, 15.90),  -- A5笔记本 x2
(5, 33, 3, 12.90);  -- 中性笔 x3
(5, 35, 1, 25.90);  -- 台卡

-- 订单6: 199.80元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(6, 22, 10, 19.90); -- 文件袋 x10

-- 订单7: 13048.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(7, 26, 1, 12999.00), -- MacBook Pro
(7, 39, 1, 49.90);    -- 游戏鼠标

-- 订单8: 75.60元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(8, 1, 10, 5.00),    -- 笔记本 x10
(8, 2, 2, 10.00),    -- 钢笔 x2
(8, 4, 1, 15.00);    -- 订书机

-- 订单9: 234.50元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(9, 24, 5, 29.90),   -- 档案盒 x5
(9, 35, 3, 25.90),   -- 台卡 x3
(9, 36, 2, 18.90);   -- 胸牌 x2

-- 订单10: 156.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(10, 27, 20, 5.90),  -- L型文件夹 x20
(10, 44, 1, 15.90);  -- 按动中性笔

-- 订单11: 6049.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(11, 25, 1, 5999.00), -- RFID系统
(11, 39, 1, 49.90);   -- 游戏鼠标

-- 订单12: 98.80元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(12, 28, 3, 15.90),  -- A5笔记本 x3
(12, 33, 2, 12.90),  -- 中性笔 x2
(12, 43, 2, 12.90);  -- 燕尾夹 x2

-- 订单13: 145.70元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(13, 22, 5, 19.90),  -- 文件袋 x5
(13, 44, 3, 15.90);  -- 按动中性笔 x3

-- 订单14: 67.80元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(14, 1, 8, 5.00),    -- 笔记本 x8
(14, 5, 10, 2.00),   -- 回形针 x10
(14, 2, 1, 10.00);   -- 钢笔

-- 订单15: 9599.00元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(15, 25, 1, 8999.00), -- M5芯片笔记本电脑
(15, 26, 0, 600.00);  -- 配件

-- 订单16: 178.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(16, 24, 3, 29.90),  -- 档案盒 x3
(16, 35, 2, 25.90),  -- 台卡 x2
(16, 42, 3, 15.90);  -- 工作证 x3

-- 订单17: 234.50元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(17, 22, 10, 19.90), -- 文件袋 x10
(17, 27, 6, 5.90);   -- L型文件夹 x6

-- 订单18: 89.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(18, 28, 4, 15.90),  -- A5笔记本 x4
(18, 43, 1, 12.90);  -- 燕尾夹

-- 订单19: 112.30元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(19, 33, 5, 12.90),  -- 中性笔 x5
(19, 44, 2, 15.90);  -- 按动中性笔 x2
(19, 45, 2, 6.90);   -- 橡皮筋 x2

-- 订单20: 156.80元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(20, 22, 5, 19.90),  -- 文件袋 x5
(20, 27, 10, 5.90),  -- L型文件夹 x10
(20, 44, 2, 15.90);  -- 按动中性笔 x2

-- 订单21: 267.50元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(21, 24, 5, 29.90),  -- 档案盒 x5
(21, 35, 4, 25.90),  -- 台卡 x4
(21, 36, 2, 18.90);  -- 胸牌 x2

-- 订单22: 12099.00元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(22, 26, 1, 12999.00); -- MacBook Pro

-- 订单23: 89.60元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(23, 1, 10, 5.00),   -- 笔记本 x10
(23, 5, 19, 2.00);   -- 回形针 x19

-- 订单24: 198.70元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(24, 28, 8, 15.90),  -- A5笔记本 x8
(24, 33, 3, 12.90);  -- 中性笔 x3

-- 订单25: 245.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(25, 22, 10, 19.90), -- 文件袋 x10
(25, 35, 2, 25.90);  -- 台卡 x2

-- 订单26: 699.00元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(26, 40, 10, 59.90), -- 笔记本礼盒 x10
(26, 39, 2, 49.90);  -- 游戏鼠标 x2

-- 订单27: 78.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(27, 1, 10, 5.00),   -- 笔记本 x10
(27, 2, 2, 10.00),   -- 钢笔 x2
(27, 4, 1, 15.00);   -- 订书机

-- 订单28: 145.60元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(28, 28, 5, 15.90),  -- A5笔记本 x5
(28, 33, 4, 12.90);  -- 中性笔 x4

-- 订单29: 212.80元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(29, 22, 8, 19.90),  -- 文件袋 x8
(29, 27, 8, 5.90);   -- L型文件夹 x8

-- 订单30: 8599.00元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(30, 25, 1, 8999.00); -- M5芯片笔记本电脑

-- 订单31: 167.40元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(31, 35, 4, 25.90),  -- 台卡 x4
(31, 36, 2, 18.90);  -- 胸牌 x2
(31, 42, 2, 15.90);  -- 工作证 x2

-- 订单32: 98.70元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(32, 28, 3, 15.90),  -- A5笔记本 x3
(32, 43, 2, 12.90),  -- 燕尾夹 x2
(32, 45, 5, 6.90);   -- 橡皮筋 x5

-- 订单33: 134.50元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(33, 22, 5, 19.90),  -- 文件袋 x5
(33, 27, 8, 5.90);   -- L型文件夹 x8

-- 订单34: 278.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(34, 24, 6, 29.90),  -- 档案盒 x6
(34, 35, 2, 25.90);  -- 台卡 x2

-- 订单35: 11049.00元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(35, 26, 1, 12999.00); -- MacBook Pro

-- 订单36: 156.70元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(36, 1, 20, 5.00),   -- 笔记本 x20
(36, 2, 3, 10.00),   -- 钢笔 x3
(36, 4, 1, 15.00);   -- 订书机

-- 订单37: 89.50元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(37, 28, 4, 15.90),  -- A5笔记本 x4
(37, 43, 1, 12.90);  -- 燕尾夹

-- 订单38: 234.80元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(38, 22, 10, 19.90), -- 文件袋 x10
(38, 35, 1, 25.90);  -- 台卡

-- 订单39: 749.90元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(39, 40, 10, 59.90), -- 笔记本礼盒 x10
(39, 39, 3, 49.90);  -- 游戏鼠标 x3

-- 订单40: 89.60元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(40, 1, 10, 5.00),   -- 笔记本 x10
(40, 5, 19, 2.00);   -- 回形针 x19

-- 订单41: 178.50元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(41, 28, 6, 15.90),  -- A5笔记本 x6
(41, 33, 3, 12.90);  -- 中性笔 x3

-- 订单42: 123.40元
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(42, 22, 5, 19.90),  -- 文件袋 x5
(42, 27, 5, 5.90);   -- L型文件夹 x5

SELECT '订单数据插入完成' AS result;
