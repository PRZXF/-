package com.office.shopping.dao;

import com.office.shopping.model.Order;
import com.office.shopping.model.OrderItem;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 订单数据访问对象
 * <p>
 * 负责订单相关的数据库操作，包括创建订单、添加订单项、获取订单列表和更新订单状态
 * </p>
 */
public class OrderDAO {
    /**
     * 创建订单
     * 
     * @param order 订单对象，包含订单信息
     * @return 订单ID，失败返回-1
     */
    public int createOrder(Order order) {
        // SQL插入语句，插入买家ID、卖家ID、总金额和状态
        String sql = "INSERT INTO orders (buyer_id, seller_id, total_amount, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) { // 创建预编译语句
            pstmt.setInt(1, order.getBuyerId()); // 设置买家ID参数
            pstmt.setInt(2, order.getSellerId()); // 设置卖家ID参数
            pstmt.setDouble(3, order.getTotalAmount()); // 设置订单总金额
            pstmt.setString(4, order.getStatus()); // 设置订单状态
            pstmt.executeUpdate(); // 执行插入操作

            // 获取生成的订单ID
            ResultSet rs = pstmt.getGeneratedKeys(); // 获取自增ID
            if (rs.next()) { // 存在生成的ID
                return rs.getInt(1); // 返回订单ID
            }
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
        return -1; // 返回失败
    }

    /**
     * 添加订单项
     * 
     * @param item 订单项对象，包含订单项信息
     */
    public void addOrderItem(OrderItem item) {
        // SQL插入语句，插入订单ID、商品ID、数量和价格
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setInt(1, item.getOrderId()); // 设置订单ID参数
            pstmt.setInt(2, item.getProductId()); // 设置商品ID参数
            pstmt.setInt(3, item.getQuantity()); // 设置商品数量
            pstmt.setDouble(4, item.getPrice()); // 设置商品价格
            pstmt.executeUpdate(); // 执行插入操作
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
    }

    /**
     * 根据买家ID获取订单列表
     * 
     * @param buyerId 买家ID
     * @return 订单列表
     */
    public List<Order> getOrdersByBuyerId(int buyerId) {
        List<Order> orders = new ArrayList<>(); // 创建订单列表
        // SQL查询语句，按订单日期降序排列
        String sql = "SELECT * FROM orders WHERE buyer_id = ? ORDER BY order_date DESC";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setInt(1, buyerId); // 设置买家ID参数
            ResultSet rs = pstmt.executeQuery(); // 执行查询
            while (rs.next()) { // 遍历结果集
                // 从数据库结果集创建订单对象
                Order order = new Order(
                        rs.getInt("id"), // 订单ID
                        rs.getInt("buyer_id"), // 买家ID
                        rs.getInt("seller_id"), // 卖家ID
                        rs.getDouble("total_amount"), // 总金额
                        rs.getTimestamp("order_date"), // 订单日期
                        rs.getString("status") // 订单状态
                );
                // 设置收货地址和发货地址
                order.setShippingAddress(rs.getString("shipping_address")); // 设置收货地址
                order.setDeliveryAddress(rs.getString("delivery_address")); // 设置发货地址
                orders.add(order); // 添加订单到列表
            }
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
        return orders; // 返回订单列表
    }

    /**
     * 根据卖家ID获取订单列表
     * 
     * @param sellerId 卖家ID
     * @return 订单列表
     */
    public List<Order> getOrdersBySellerId(int sellerId) {
        List<Order> orders = new ArrayList<>(); // 创建订单列表
        // SQL查询语句，按订单日期降序排列
        String sql = "SELECT * FROM orders WHERE seller_id = ? ORDER BY order_date DESC";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setInt(1, sellerId); // 设置卖家ID参数
            ResultSet rs = pstmt.executeQuery(); // 执行查询
            while (rs.next()) { // 遍历结果集
                // 从数据库结果集创建订单对象
                Order order = new Order(
                        rs.getInt("id"), // 订单ID
                        rs.getInt("buyer_id"), // 买家ID
                        rs.getInt("seller_id"), // 卖家ID
                        rs.getDouble("total_amount"), // 总金额
                        rs.getTimestamp("order_date"), // 订单日期
                        rs.getString("status") // 订单状态
                );
                // 设置收货地址和发货地址
                order.setShippingAddress(rs.getString("shipping_address")); // 设置收货地址
                order.setDeliveryAddress(rs.getString("delivery_address")); // 设置发货地址
                orders.add(order); // 添加订单到列表
            }
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
        return orders; // 返回订单列表
    }

    /**
     * 根据订单ID获取订单信息
     * 
     * @param orderId 订单ID
     * @return 订单对象，不存在返回null
     */
    public Order getOrderById(int orderId) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("buyer_id"),
                        rs.getInt("seller_id"),
                        rs.getDouble("total_amount"),
                        rs.getTimestamp("order_date"),
                        rs.getString("status")
                );
                order.setShippingAddress(rs.getString("shipping_address"));
                order.setDeliveryAddress(rs.getString("delivery_address"));
                return order;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 根据订单ID获取订单项列表
     * 
     * @param orderId 订单ID
     * @return 订单项列表
     */
    public List<OrderItem> getOrderItemsByOrderId(int orderId) {
        List<OrderItem> items = new ArrayList<>(); // 创建订单项列表
        // SQL查询语句
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setInt(1, orderId); // 设置订单ID参数
            ResultSet rs = pstmt.executeQuery(); // 执行查询
            while (rs.next()) { // 遍历结果集
                // 从数据库结果集创建订单项对象
                items.add(new OrderItem(
                        rs.getInt("id"), // 订单项ID
                        rs.getInt("order_id"), // 订单ID
                        rs.getInt("product_id"), // 商品ID
                        rs.getInt("quantity"), // 数量
                        rs.getDouble("price") // 价格
                ));
            }
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
        return items; // 返回订单项列表
    }

    /**
     * 更新订单状态
     * 
     * @param orderId 订单ID
     * @param status  新的订单状态
     */
    public void updateOrderStatus(int orderId, String status) {
        // SQL更新语句
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setString(1, status); // 设置新的订单状态
            pstmt.setInt(2, orderId); // 设置订单ID
            pstmt.executeUpdate(); // 执行更新操作
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
    }

    /**
     * 获取所有订单（供管理员使用）
     * 
     * @return 所有订单列表
     */
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>(); // 创建订单列表
        // SQL查询语句，按订单日期降序排列
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            ResultSet rs = pstmt.executeQuery(); // 执行查询
            while (rs.next()) { // 遍历结果集
                // 从数据库结果集创建订单对象
                Order order = new Order(
                        rs.getInt("id"), // 订单ID
                        rs.getInt("buyer_id"), // 买家ID
                        rs.getInt("seller_id"), // 卖家ID
                        rs.getDouble("total_amount"), // 订单总金额
                        rs.getDate("order_date"), // 订单日期
                        rs.getString("status") // 订单状态
                );
                // 设置其他字段
                order.setShippingAddress(rs.getString("shipping_address")); // 设置收货地址
                order.setDeliveryAddress(rs.getString("delivery_address")); // 设置发货地址
                orders.add(order); // 添加到订单列表
            }
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
        return orders; // 返回订单列表
    }

    /**
     * 分页获取所有订单
     * 
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页数量
     * @return 订单列表
     */
    public List<Order> getAllOrdersWithPage(int pageNum, int pageSize) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC LIMIT ?, ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, (pageNum - 1) * pageSize);
            pstmt.setInt(2, pageSize);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("buyer_id"),
                        rs.getInt("seller_id"),
                        rs.getDouble("total_amount"),
                        rs.getTimestamp("order_date"),
                        rs.getString("status"));
                order.setShippingAddress(rs.getString("shipping_address"));
                order.setDeliveryAddress(rs.getString("delivery_address"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * 分页获取指定状态的订单
     * 
     * @param status   订单状态
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页数量
     * @return 订单列表
     */
    public List<Order> getOrdersByStatusWithPage(String status, int pageNum, int pageSize) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE status = ? ORDER BY order_date DESC LIMIT ?, ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, (pageNum - 1) * pageSize);
            pstmt.setInt(3, pageSize);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("buyer_id"),
                        rs.getInt("seller_id"),
                        rs.getDouble("total_amount"),
                        rs.getTimestamp("order_date"),
                        rs.getString("status"));
                order.setShippingAddress(rs.getString("shipping_address"));
                order.setDeliveryAddress(rs.getString("delivery_address"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * 搜索订单（支持订单ID、买家ID、卖家ID搜索）
     * 
     * @param keyword  搜索关键词
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页数量
     * @return 订单列表
     */
    public List<Order> searchOrders(String keyword, int pageNum, int pageSize) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE id LIKE ? OR buyer_id LIKE ? OR seller_id LIKE ? ORDER BY order_date DESC LIMIT ?, ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setInt(4, (pageNum - 1) * pageSize);
            pstmt.setInt(5, pageSize);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("buyer_id"),
                        rs.getInt("seller_id"),
                        rs.getDouble("total_amount"),
                        rs.getTimestamp("order_date"),
                        rs.getString("status"));
                order.setShippingAddress(rs.getString("shipping_address"));
                order.setDeliveryAddress(rs.getString("delivery_address"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * 获取订单总数
     * 
     * @return 订单总数
     */
    public int getOrderCount() {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 获取指定状态的订单数量
     * 
     * @param status 订单状态
     * @return 订单数量
     */
    public int getOrderCountByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 获取搜索结果数量
     * 
     * @param keyword 搜索关键词
     * @return 订单数量
     */
    public int searchOrderCount(String keyword) {
        String sql = "SELECT COUNT(*) FROM orders WHERE id LIKE ? OR buyer_id LIKE ? OR seller_id LIKE ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 更新订单收货地址（用户地址）
     * 
     * @param orderId         订单ID
     * @param shippingAddress 新的收货地址
     */
    public void updateShippingAddress(int orderId, String shippingAddress) {
        // SQL更新语句
        String sql = "UPDATE orders SET shipping_address = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setString(1, shippingAddress); // 设置新的收货地址
            pstmt.setInt(2, orderId); // 设置订单ID
            pstmt.executeUpdate(); // 执行更新操作
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
    }

    /**
     * 更新订单发货地址（商家地址）
     * 
     * @param orderId         订单ID
     * @param deliveryAddress 新的发货地址
     */
    public void updateDeliveryAddress(int orderId, String deliveryAddress) {
        // SQL更新语句
        String sql = "UPDATE orders SET delivery_address = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setString(1, deliveryAddress); // 设置新的发货地址
            pstmt.setInt(2, orderId); // 设置订单ID
            pstmt.executeUpdate(); // 执行更新操作
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
    }

    /**
     * 获取按日期统计的账单数据（全局）
     * @param type 日期类型: day, month, year
     * @return 统计结果列表 [日期, 实付金额, 原价, 抽成利润]
     */
    public List<String[]> getBillStatsByDate(String type) {
        return getBillStatsByDate(type, 0);
    }

    /**
     * 获取按日期统计的账单数据（按商家过滤）
     * @param type 日期类型: day, month, year
     * @param sellerId 商家ID（0表示不过滤，返回所有商家的数据）
     * @return 统计结果列表 [日期, 实付金额, 原价, 抽成利润]
     */
    public List<String[]> getBillStatsByDate(String type, int sellerId) {
        List<String[]> stats = new ArrayList<>();
        String dateFormat;
        switch (type) {
            case "year": dateFormat = "%Y"; break;
            case "month": dateFormat = "%Y-%m"; break;
            default: dateFormat = "%Y-%m-%d";
        }
        
        // 只统计已完成的订单
        // 实付金额 = total_amount（买家实际支付的金额）
        // 原价 = 所有订单项的原价总和（从order_items表计算）
        // 抽成利润 = 实付金额 * 抽成比例（假设抽成比例为15%）
        String sql;
        if (sellerId > 0) {
            // 按商家过滤：只统计该商家的订单（通过order_items表的product_id关联到products表的seller_id）
            sql = "SELECT date_format(o.order_date, ?) as date_str, " +
                  "SUM(o.total_amount) as total_actual_pay, " +
                  "SUM(COALESCE(oi.price * oi.quantity, 0)) as total_original_price, " +
                  "SUM(o.total_amount * 0.15) as total_profit " +
                  "FROM orders o " +
                  "LEFT JOIN order_items oi ON o.id = oi.order_id " +
                  "LEFT JOIN products p ON oi.product_id = p.id " +
                  "WHERE o.status = 'completed' AND p.seller_id = ? " +
                  "GROUP BY date_str " +
                  "ORDER BY date_str";
        } else {
            sql = "SELECT date_format(o.order_date, ?) as date_str, " +
                  "SUM(o.total_amount) as total_actual_pay, " +
                  "SUM(COALESCE(oi.price * oi.quantity, 0)) as total_original_price, " +
                  "SUM(o.total_amount * 0.15) as total_profit " +
                  "FROM orders o " +
                  "LEFT JOIN order_items oi ON o.id = oi.order_id " +
                  "WHERE o.status = 'completed' " +
                  "GROUP BY date_str " +
                  "ORDER BY date_str";
        }
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dateFormat);
            if (sellerId > 0) {
                pstmt.setInt(2, sellerId);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String[] row = new String[4];
                row[0] = rs.getString("date_str");
                row[1] = String.valueOf(rs.getDouble("total_actual_pay"));
                row[2] = String.valueOf(rs.getDouble("total_original_price"));
                row[3] = String.valueOf(rs.getDouble("total_profit"));
                stats.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }
}