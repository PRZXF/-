-- 更新商品状态为中文
USE office_shopping;

-- 将旧的状态值更新为中文
UPDATE products SET status = '上架' WHERE status = 'on_shelf';
UPDATE products SET status = '下架' WHERE status = 'off_shelf';

-- 查看更新结果
SELECT status, COUNT(*) AS count FROM products GROUP BY status;
