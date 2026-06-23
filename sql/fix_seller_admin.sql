-- 修复商品表中商家为管理员的问题
-- 将seller_id为1（管理员）的商品修改为其他商家

USE office_shopping;

-- 1. 首先查看当前商品表中seller_id=1的商品数量
SELECT COUNT(*) AS admin_seller_count 
FROM products 
WHERE seller_id = 1;

-- 2. 如果存在商家为管理员的商品，将其修改为seller1(id=2)
UPDATE products 
SET seller_id = 2 
WHERE seller_id = 1;

-- 3. 验证修改结果
SELECT id, name, seller_id 
FROM products 
WHERE seller_id IN (1, 2) 
ORDER BY seller_id;

-- 4. 查看所有商家的商品统计
SELECT 
    u.name AS seller_name, 
    u.id AS seller_id, 
    COUNT(p.id) AS product_count 
FROM users u 
LEFT JOIN products p ON u.id = p.seller_id 
WHERE u.role = 'seller' 
GROUP BY u.id, u.name 
ORDER BY u.id;
