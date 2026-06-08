package com.office.shopping.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 插入测试订单数据
 */
public class InsertTestData {
    
    public static void main(String[] args) {
        insertOrderData();
        System.out.println("测试数据插入完成!");
    }
    
    public static void insertOrderData() {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            
            // 插入订单数据
            String orderSql = "INSERT INTO orders (buyer_id, seller_id, total_amount, order_date, status) VALUES (?, ?, ?, ?, 'completed')";
            try (PreparedStatement pstmt = conn.prepareStatement(orderSql)) {
                
                // 2025年12月订单
                addOrder(pstmt, 5, 2, 58.70, "2025-12-01 10:30:00");
                addOrder(pstmt, 5, 3, 159.60, "2025-12-05 14:20:00");
                addOrder(pstmt, 5, 4, 9048.90, "2025-12-10 09:15:00");
                addOrder(pstmt, 5, 2, 125.80, "2025-12-15 16:45:00");
                addOrder(pstmt, 5, 3, 89.70, "2025-12-20 11:30:00");
                addOrder(pstmt, 5, 2, 199.80, "2025-12-25 15:00:00");
                addOrder(pstmt, 5, 4, 13048.90, "2025-12-30 10:00:00");
                
                // 2026年1月订单
                addOrder(pstmt, 5, 2, 75.60, "2026-01-03 09:30:00");
                addOrder(pstmt, 5, 3, 234.50, "2026-01-08 14:10:00");
                addOrder(pstmt, 5, 2, 156.90, "2026-01-12 11:20:00");
                addOrder(pstmt, 5, 4, 6049.90, "2026-01-18 16:00:00");
                addOrder(pstmt, 5, 3, 98.80, "2026-01-22 10:45:00");
                addOrder(pstmt, 5, 2, 145.70, "2026-01-28 15:30:00");
                
                // 2026年2月订单
                addOrder(pstmt, 5, 2, 67.80, "2026-02-02 09:15:00");
                addOrder(pstmt, 5, 4, 9599.00, "2026-02-06 14:30:00");
                addOrder(pstmt, 5, 3, 178.90, "2026-02-10 11:00:00");
                addOrder(pstmt, 5, 2, 234.50, "2026-02-15 16:20:00");
                addOrder(pstmt, 5, 3, 89.90, "2026-02-20 10:00:00");
                addOrder(pstmt, 5, 2, 112.30, "2026-02-25 15:45:00");
                
                // 2026年3月订单
                addOrder(pstmt, 5, 2, 156.80, "2026-03-01 09:00:00");
                addOrder(pstmt, 5, 3, 267.50, "2026-03-05 14:15:00");
                addOrder(pstmt, 5, 4, 12099.00, "2026-03-10 11:30:00");
                addOrder(pstmt, 5, 2, 89.60, "2026-03-15 16:00:00");
                addOrder(pstmt, 5, 3, 198.70, "2026-03-20 10:20:00");
                addOrder(pstmt, 5, 2, 245.90, "2026-03-25 15:10:00");
                addOrder(pstmt, 5, 4, 699.00, "2026-03-30 09:45:00");
                
                // 2026年4月订单
                addOrder(pstmt, 5, 2, 78.90, "2026-04-02 14:00:00");
                addOrder(pstmt, 5, 3, 145.60, "2026-04-06 10:30:00");
                addOrder(pstmt, 5, 2, 212.80, "2026-04-10 15:20:00");
                addOrder(pstmt, 5, 4, 8599.00, "2026-04-15 11:00:00");
                addOrder(pstmt, 5, 3, 167.40, "2026-04-20 16:45:00");
                addOrder(pstmt, 5, 2, 98.70, "2026-04-25 10:15:00");
                
                // 2026年5月订单
                addOrder(pstmt, 5, 2, 134.50, "2026-05-01 09:30:00");
                addOrder(pstmt, 5, 3, 278.90, "2026-05-05 14:00:00");
                addOrder(pstmt, 5, 4, 11049.00, "2026-05-10 11:20:00");
                addOrder(pstmt, 5, 2, 156.70, "2026-05-15 16:30:00");
                addOrder(pstmt, 5, 3, 89.50, "2026-05-20 10:00:00");
                addOrder(pstmt, 5, 2, 234.80, "2026-05-25 15:45:00");
                addOrder(pstmt, 5, 4, 749.90, "2026-05-30 09:15:00");
                
                // 2026年6月订单
                addOrder(pstmt, 5, 2, 89.60, "2026-06-01 14:20:00");
                addOrder(pstmt, 5, 3, 178.50, "2026-06-03 10:00:00");
                addOrder(pstmt, 5, 2, 123.40, "2026-06-05 15:30:00");
            }
            
            conn.commit();
            System.out.println("订单数据插入成功!");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private static void addOrder(PreparedStatement pstmt, int buyerId, int sellerId, double amount, String date) throws SQLException {
        pstmt.setInt(1, buyerId);
        pstmt.setInt(2, sellerId);
        pstmt.setDouble(3, amount);
        pstmt.setString(4, date);
        pstmt.addBatch();
    }
}
