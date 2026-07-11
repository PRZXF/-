# Office Shopping System - 电商购物系统

基于 Java Swing + MySQL 构建的桌面电商购物系统，支持买家、卖家、管理员三种角色，集成 AI 图像识别、积分商城、订单管理等功能。

## 技术栈

- **语言**: Java 8+ / Python 3.x
- **框架**: Java Swing (桌面GUI)
- **数据库**: MySQL 8.0
- **图像识别**: YOLOv8 (PyTorch)
- **依赖**: MySQL Connector, Apache POI, Log4j, Commons IO

## 功能模块

### 买家功能
- 用户注册/登录
- 商品浏览与搜索
- 购物车管理
- 订单管理（下单、支付、评价）
- 个人中心（钱包、优惠券、积分）
- **积分商城**（积分兑换商品）
- **AI图像搜物**（拍照识别商品）
- 收藏夹与好友系统

### 卖家功能
- 商品管理（上架、下架、编辑）
- 订单管理（发货、售后）
- 店铺管理（地址、信息）
- 销售统计图表

### 管理员功能
- 用户管理（买家、卖家审核）
- 商品审核与管理
- 订单管理
- 系统数据管理
- 轮播图管理
- 积分商品管理

## 项目结构

```
├── src/                    # Java源代码
│   └── com/office/shopping/
│       ├── controller/     # GUI控制器（窗口、面板）
│       ├── dao/            # 数据访问层
│       ├── model/          # 数据模型（实体类）
│       ├── service/        # 业务逻辑层
│       ├── util/           # 工具类（AI客户端、日志等）
│       └── data/           # 运行时数据文件
├── bin/                    # 编译后的字节码
├── lib/                    # Java依赖库
├── sql/                    # 数据库脚本
├── ai_service/             # Python AI图像识别服务
└── .gitignore
```

## 快速开始

### 1. 环境要求

- JDK 8 或更高版本
- MySQL 8.0 或更高版本
- Python 3.8+（可选，用于AI图像识别）

### 2. 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE office_shopping CHARACTER SET utf8mb4;
```

2. 依次执行 SQL 脚本：
```bash
# 1. 创建基础表
mysql -u root -p office_shopping < sql/create_tables.sql

# 2. 创建触发器
mysql -u root -p office_shopping < sql/create_triggers.sql

# 3. 创建存储过程
mysql -u root -p office_shopping < sql/action_log_procedure.sql

# 4. 插入初始数据
mysql -u root -p office_shopping < sql/insert_data.sql

# 5. 创建积分商品表
mysql -u root -p office_shopping < sql/create_point_product_table.sql

# 6. 插入积分商品数据
mysql -u root -p office_shopping < sql/insert_point_products.sql

# 其他可选脚本
mysql -u root -p office_shopping < sql/add_test_users.sql
mysql -u root -p office_shopping < sql/create_favorites_table.sql
mysql -u root -p office_shopping < sql/carousels.sql
```

3. 修改数据库连接配置（`src/com/office/shopping/dao/DBUtil.java`）：
```java
private static final String URL = "jdbc:mysql://localhost:3306/office_shopping?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
private static final String USER = "root";
private static final String PASSWORD = "123456";
```

### 3. 编译运行

**编译项目：**
```bash
cd d:\数据库应用开发
mkdir bin
javac -encoding UTF-8 -d bin -cp lib/* src/com/office/shopping/**/*.java
```

**运行项目：**
```bash
java -cp bin;lib/* com.office.shopping.controller.GUIMain
```

### 4. AI图像识别服务（可选）

```bash
# 安装依赖
pip install -r ai_service/requirements.txt

# 启动服务
python ai_service/image_recognition.py
```

## 测试账户

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 卖家 | seller | 123456 |
| 买家 | buyer | 123456 |

## 核心技术亮点

### 事务管理
系统在评论功能中实现了显式事务管理，确保数据一致性：
- 使用 `conn.setAutoCommit(false)` 开启手动事务
- 评论插入与差评日志记录作为原子操作
- 异常时自动回滚，确保数据完整性

### 积分系统
- 购买商品获得积分（1元 = 10积分）
- 积分商城兑换商品
- 支持积分区间筛选与排序

### AI图像识别
- 集成 YOLOv8 模型进行商品识别
- 支持拍照上传识别
- 自动关联数据库中的商品

## 许可证

MIT License

## 项目版本

v1.0 - 最终版本
