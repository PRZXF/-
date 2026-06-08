package com.office.shopping.dao;

import com.office.shopping.model.User;
import com.office.shopping.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问对象
 * <p>
 * 负责用户相关的数据库操作，包括获取用户信息和添加用户
 * </p>
 */
public class UserDAO {
    /**
     * 根据用户名获取用户信息
     * 
     * @param username 用户名
     * @return 用户对象，不存在返回null
     */
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?"; // SQL查询语句
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setString(1, username); // 设置用户名参数
            ResultSet rs = pstmt.executeQuery(); // 执行查询
            if (rs.next()) { // 存在用户记录
                // 从数据库结果集创建用户对象
                User user = new User(
                        rs.getInt("id"), // 用户ID
                        rs.getString("username"), // 用户名
                        rs.getString("password"), // 密码
                        rs.getString("role"), // 角色
                        rs.getString("name"), // 真实姓名
                        rs.getString("email"), // 邮箱
                        rs.getString("phone") // 手机号
                );
                // 尝试获取创建时间（如果字段存在）
                try {
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                } catch (SQLException e) {
                    // 字段不存在，忽略
                }
                // 尝试获取积分（如果字段存在）
                try {
                    user.setPoints(rs.getInt("points"));
                } catch (SQLException e) {
                    // 字段不存在，忽略
                }
                return user;
            }
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
        return null; // 返回null表示不存在
    }

    /**
     * 根据ID获取用户信息
     * 
     * @param id 用户ID
     * @return 用户对象，不存在返回null
     */
    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?"; // SQL查询语句
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setInt(1, id); // 设置用户ID参数
            ResultSet rs = pstmt.executeQuery(); // 执行查询
            if (rs.next()) { // 存在用户记录
                // 从数据库结果集创建用户对象
                User user = new User(
                        rs.getInt("id"), // 用户ID
                        rs.getString("username"), // 用户名
                        rs.getString("password"), // 密码
                        rs.getString("role"), // 角色
                        rs.getString("name"), // 真实姓名
                        rs.getString("email"), // 邮箱
                        rs.getString("phone") // 手机号
                );
                // 尝试获取创建时间（如果字段存在）
                try {
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                } catch (SQLException e) {
                    // 字段不存在，忽略
                }
                // 尝试获取积分（如果字段存在）
                try {
                    user.setPoints(rs.getInt("points"));
                } catch (SQLException e) {
                    // 字段不存在，忽略
                }
                return user;
            }
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
        return null; // 返回null表示不存在
    }

    /**
     * 添加新用户
     * 
     * @param user 用户对象，包含用户信息
     */
    public void addUser(User user) {
        // SQL插入语句（兼容有无created_at字段的表）
        String sql = "INSERT INTO users (username, password, role, name, email, phone) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql)) { // 创建预编译语句
            pstmt.setString(1, user.getUsername()); // 设置用户名
            pstmt.setString(2, user.getPassword()); // 设置密码
            pstmt.setString(3, user.getRole()); // 设置角色
            pstmt.setString(4, user.getName()); // 设置真实姓名
            pstmt.setString(5, user.getEmail()); // 设置邮箱
            pstmt.setString(6, user.getPhone()); // 设置手机号
            pstmt.executeUpdate(); // 执行插入操作
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
    }

    /**
     * 获取所有非管理员用户
     */
    public List<User> getAllUsersExceptAdmin() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role != 'admin' ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"));
                try {
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                } catch (SQLException e) {
                    // 字段不存在，忽略
                }
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * 获取按日期统计的用户数量
     * 
     * @param type 日期类型: day, month, year
     * @return 统计结果列表，每行包含日期字符串和各类用户数量
     */
    public List<String[]> getUserStatsByDate(String type) {
        List<String[]> stats = new ArrayList<>();
        String dateFormat;
        switch (type) {
            case "year":
                dateFormat = "%Y";
                break;
            case "month":
                dateFormat = "%Y-%m";
                break;
            default:
                dateFormat = "%Y-%m-%d";
        }

        String sql = "SELECT date_format(created_at, ?) as date_str, " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN role = 'seller' THEN 1 ELSE 0 END) as sellers, " +
                "SUM(CASE WHEN role = 'buyer' THEN 1 ELSE 0 END) as buyers " +
                "FROM users WHERE role != 'admin' " +
                "GROUP BY date_format(created_at, ?) " +
                "ORDER BY date_str";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dateFormat);
            pstmt.setString(2, dateFormat);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                stats.add(new String[] {
                        rs.getString("date_str"),
                        String.valueOf(rs.getInt("total")),
                        String.valueOf(rs.getInt("sellers")),
                        String.valueOf(rs.getInt("buyers"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    /**
     * 获取用户总数统计
     */
    public int[] getUserCountStats() {
        int[] counts = new int[3]; // [总用户数, 商家数, 买家数]
        String sql = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN role = 'seller' THEN 1 ELSE 0 END) as sellers, " +
                "SUM(CASE WHEN role = 'buyer' THEN 1 ELSE 0 END) as buyers " +
                "FROM users WHERE role != 'admin'";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                counts[0] = rs.getInt("total");
                counts[1] = rs.getInt("sellers");
                counts[2] = rs.getInt("buyers");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return counts;
    }
}