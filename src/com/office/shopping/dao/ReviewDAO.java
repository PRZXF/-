package com.office.shopping.dao;

import com.office.shopping.model.Review;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 评论数据访问对象
 */
public class ReviewDAO {

    /**
     * 添加评论
     * 同时调用存储过程记录差评日志到sys_data表（评分≤2分时）
     */
    public boolean addReview(Review review) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // 开启事务

            // 1. 插入评论到 reviews 表
            String insertSql = "INSERT INTO reviews (product_id, user_id, order_id, rating, content, create_time) VALUES (?, ?, ?, ?, ?, NOW())";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setInt(1, review.getProductId());
                pstmt.setInt(2, review.getUserId());
                pstmt.setInt(3, review.getOrderId());
                pstmt.setInt(4, review.getRating());
                pstmt.setString(5, review.getContent());
                pstmt.executeUpdate();
            }

            // 2. 调用存储过程记录差评日志
            String callSql = "{call add_goods_evaluate_log(?, ?, ?, ?, ?)}";
            try (CallableStatement cstmt = conn.prepareCall(callSql)) {
                cstmt.setInt(1, review.getUserId());
                cstmt.setInt(2, review.getProductId());
                cstmt.setString(3, String.valueOf(review.getOrderId()));
                cstmt.setInt(4, review.getRating());
                cstmt.setString(5, review.getContent());
                cstmt.execute();
            }

            conn.commit(); // 提交事务
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback(); // 回滚事务
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // 恢复自动提交
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 根据商品ID获取评论列表
     */
    public List<Review> getReviewsByProductId(int productId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT r.*, u.username, u.name FROM reviews r " +
                "LEFT JOIN users u ON r.user_id = u.id " +
                "WHERE r.product_id = ? ORDER BY r.create_time DESC";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Review review = new Review();
                review.setId(rs.getInt("id"));
                review.setProductId(rs.getInt("product_id"));
                review.setUserId(rs.getInt("user_id"));
                review.setOrderId(rs.getInt("order_id"));
                review.setRating(rs.getInt("rating"));
                review.setContent(rs.getString("content"));
                review.setCreateTime(rs.getTimestamp("create_time"));
                review.setUsername(rs.getString("username"));
                reviews.add(review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reviews;
    }

    /**
     * 获取商品的好评率（4-5星为好评）
     */
    public double getPositiveRate(int productId) {
        String sql = "SELECT COUNT(*) as total, SUM(CASE WHEN rating >= 4 THEN 1 ELSE 0 END) as positive FROM reviews WHERE product_id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int total = rs.getInt("total");
                int positive = rs.getInt("positive");
                if (total == 0) {
                    return 0.0;
                }
                return (double) positive / total * 100;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * 获取商品的评论数量
     */
    public int getReviewCount(int productId) {
        String sql = "SELECT COUNT(*) FROM reviews WHERE product_id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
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
     * 检查订单是否已评论
     */
    public boolean hasReviewed(int orderId) {
        String sql = "SELECT COUNT(*) FROM reviews WHERE order_id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 创建评论表
     */
    public void createReviewTable() {
        String sql = "CREATE TABLE IF NOT EXISTS reviews (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "product_id INT NOT NULL, " +
                "user_id INT NOT NULL, " +
                "order_id INT NOT NULL, " +
                "rating INT NOT NULL, " +
                "content TEXT, " +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (product_id) REFERENCES products(id), " +
                "FOREIGN KEY (user_id) REFERENCES users(id), " +
                "FOREIGN KEY (order_id) REFERENCES orders(id)" +
                ")";
        try (Connection conn = DBUtil.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Created table: reviews");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
