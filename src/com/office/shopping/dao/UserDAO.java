package com.office.shopping.dao;

import com.office.shopping.model.User;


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
                // 尝试获取状态（如果字段存在）
                try {
                    user.setStatus(rs.getString("status"));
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
                // 尝试获取状态（如果字段存在）
                try {
                    user.setStatus(rs.getString("status"));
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
     * @return 新插入用户的ID
     */
    public int addUser(User user) {
        // SQL插入语句（包含状态字段）
        String sql = "INSERT INTO users (username, password, role, name, email, phone, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection(); // 获取数据库连接
                PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) { // 创建预编译语句
            pstmt.setString(1, user.getUsername()); // 设置用户名
            pstmt.setString(2, user.getPassword()); // 设置密码
            pstmt.setString(3, user.getRole()); // 设置角色
            pstmt.setString(4, user.getName()); // 设置真实姓名
            pstmt.setString(5, user.getEmail()); // 设置邮箱
            pstmt.setString(6, user.getPhone()); // 设置手机号

            // 设置状态：商家默认未审核，买家默认正常
            String status = user.getStatus();
            if (status == null || status.isEmpty()) {
                if ("seller".equals(user.getRole())) {
                    status = "unverified"; // 商家注册后为未审核状态
                } else {
                    status = "normal"; // 买家直接为正常状态
                }
            }
            pstmt.setString(7, status);
            pstmt.executeUpdate(); // 执行插入操作
            
            // 获取自动生成的ID
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) { // 捕获SQL异常
            e.printStackTrace(); // 打印异常信息
        }
        return -1;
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
                try {
                    user.setPoints(rs.getInt("points"));
                } catch (SQLException e) {
                    // 字段不存在，忽略
                }
                try {
                    user.setStatus(rs.getString("status"));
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
     * 根据角色获取用户列表
     * 
     * @param role 用户角色
     * @return 用户列表
     */
    public List<User> getUsersByRole(String role) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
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
                try {
                    user.setPoints(rs.getInt("points"));
                } catch (SQLException e) {
                    // 字段不存在，忽略
                }
                try {
                    user.setStatus(rs.getString("status"));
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
     * 根据角色和状态获取用户列表
     * 
     * @param role   用户角色
     * @param status 用户状态
     * @return 用户列表
     */
    public List<User> getUsersByRoleAndStatus(String role, String status) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? AND status = ? ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            pstmt.setString(2, status);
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
                try {
                    user.setPoints(rs.getInt("points"));
                } catch (SQLException e) {
                    // 字段不存在，忽略
                }
                try {
                    user.setStatus(rs.getString("status"));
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
     * 更新用户状态
     * 
     * @param userId 用户ID
     * @param status 新状态
     * @return 是否更新成功
     */
    public boolean updateUserStatus(int userId, String status) {
        String sql = "UPDATE users SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, userId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取用户状态统计
     * 
     * @param role 用户角色（null表示所有角色，排除admin）
     * @return 统计结果 [总数, 未审核, 审核中, 有异常, 正常]
     */
    public int[] getUserStatusStats(String role) {
        int[] counts = new int[5]; // [总数, 未审核, 审核中, 有异常, 正常]
        String sql;
        if (role != null && !role.isEmpty()) {
            sql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'unverified' THEN 1 ELSE 0 END) as unverified, " +
                    "SUM(CASE WHEN status = 'reviewing' THEN 1 ELSE 0 END) as reviewing, " +
                    "SUM(CASE WHEN status = 'abnormal' THEN 1 ELSE 0 END) as abnormal, " +
                    "SUM(CASE WHEN status = 'normal' THEN 1 ELSE 0 END) as normal " +
                    "FROM users WHERE role = ?";
        } else {
            sql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'unverified' THEN 1 ELSE 0 END) as unverified, " +
                    "SUM(CASE WHEN status = 'reviewing' THEN 1 ELSE 0 END) as reviewing, " +
                    "SUM(CASE WHEN status = 'abnormal' THEN 1 ELSE 0 END) as abnormal, " +
                    "SUM(CASE WHEN status = 'normal' THEN 1 ELSE 0 END) as normal " +
                    "FROM users WHERE role != 'admin'";
        }
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (role != null && !role.isEmpty()) {
                pstmt.setString(1, role);
            }
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                counts[0] = rs.getInt("total");
                counts[1] = rs.getInt("unverified");
                counts[2] = rs.getInt("reviewing");
                counts[3] = rs.getInt("abnormal");
                counts[4] = rs.getInt("normal");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return counts;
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

    /**
     * 更新用户信息
     * 
     * @param user 用户对象，包含要更新的信息
     * @return 是否更新成功
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, phone = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPhone());
            pstmt.setInt(4, user.getId());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 分页获取指定角色的用户列表
     * 
     * @param role     用户角色
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页数量
     * @return 用户列表
     */
    public List<User> getUsersByRoleWithPage(String role, int pageNum, int pageSize) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY id LIMIT ?, ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            pstmt.setInt(2, (pageNum - 1) * pageSize);
            pstmt.setInt(3, pageSize);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                User user = createUserFromResultSet(rs);
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * 分页获取指定角色和状态的用户列表
     * 
     * @param role     用户角色
     * @param status   用户状态
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页数量
     * @return 用户列表
     */
    public List<User> getUsersByRoleAndStatusWithPage(String role, String status, int pageNum, int pageSize) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? AND status = ? ORDER BY id LIMIT ?, ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            pstmt.setString(2, status);
            pstmt.setInt(3, (pageNum - 1) * pageSize);
            pstmt.setInt(4, pageSize);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                User user = createUserFromResultSet(rs);
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * 搜索用户（支持用户名、姓名、邮箱搜索）
     * 
     * @param role     用户角色
     * @param keyword  搜索关键词
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页数量
     * @return 用户列表
     */
    public List<User> searchUsers(String role, String keyword, int pageNum, int pageSize) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? AND (username LIKE ? OR name LIKE ? OR email LIKE ?) ORDER BY id LIMIT ?, ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            pstmt.setString(2, "%" + keyword + "%");
            pstmt.setString(3, "%" + keyword + "%");
            pstmt.setString(4, "%" + keyword + "%");
            pstmt.setInt(5, (pageNum - 1) * pageSize);
            pstmt.setInt(6, pageSize);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                User user = createUserFromResultSet(rs);
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * 获取指定角色的用户总数
     * 
     * @param role 用户角色
     * @return 用户总数
     */
    public int getUserCountByRole(String role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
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
     * 获取指定角色和状态的用户总数
     * 
     * @param role   用户角色
     * @param status 用户状态
     * @return 用户总数
     */
    public int getUserCountByRoleAndStatus(String role, String status) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ? AND status = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            pstmt.setString(2, status);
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
     * 搜索用户数量
     * 
     * @param role    用户角色
     * @param keyword 搜索关键词
     * @return 用户数量
     */
    public int searchUserCount(String role, String keyword) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ? AND (username LIKE ? OR name LIKE ? OR email LIKE ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            pstmt.setString(2, "%" + keyword + "%");
            pstmt.setString(3, "%" + keyword + "%");
            pstmt.setString(4, "%" + keyword + "%");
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
     * 更新用户积分
     * 
     * @param userId 用户ID
     * @param points 要增加的积分（正数增加，负数减少）
     * @return 是否更新成功
     */
    public boolean updateUserPoints(int userId, int points) {
        String sql = "UPDATE users SET points = points + ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, points);
            pstmt.setInt(2, userId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 从ResultSet创建User对象（抽取方法复用）
     */
    private User createUserFromResultSet(ResultSet rs) throws SQLException {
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
        try {
            user.setPoints(rs.getInt("points"));
        } catch (SQLException e) {
            // 字段不存在，忽略
        }
        try {
            user.setStatus(rs.getString("status"));
        } catch (SQLException e) {
            // 字段不存在，忽略
        }
        return user;
    }
}