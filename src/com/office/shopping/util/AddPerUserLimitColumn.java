package com.office.shopping.util;

import com.office.shopping.util.DBUtil;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 添加每人限领字段到优惠券表
 */
public class AddPerUserLimitColumn {
    public static void main(String[] args) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            
            String sql = "ALTER TABLE coupons ADD COLUMN per_user_limit INT DEFAULT 0";
            stmt.executeUpdate(sql);
            System.out.println("字段 per_user_limit 添加成功！");
            
        } catch (SQLException e) {
            if (e.getErrorCode() == 1060) { // MySQL: Duplicate column name
                System.out.println("字段 per_user_limit 已存在，无需重复添加。");
            } else {
                e.printStackTrace();
            }
        }
    }
}
