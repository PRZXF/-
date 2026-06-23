CREATE TABLE IF NOT EXISTS carousels (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '轮播图名称',
    image_path VARCHAR(500) NOT NULL COMMENT '轮播图路径',
    status INT DEFAULT 1 COMMENT '状态：1-展示中，0-已隐藏',
    description VARCHAR(500) DEFAULT '' COMMENT '描述',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

INSERT INTO carousels (name, image_path, status, description, sort_order) VALUES
('Banner 1', 'img/ad/efa97a9d9225ba10eae997c1383b202c.png', 1, 'Promotional banner 1', 1),
('Banner 2', 'img/ad/4ebc6904f62273cf70eebbe8973bbfc1.png', 1, 'Promotional banner 2', 2);