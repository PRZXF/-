package com.office.shopping.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI训练数据DAO
 */
public class AITrainingDataDAO {

    /**
     * 获取所有AI训练数据
     */
    public List<Map<String, Object>> getAllTrainingData() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT * FROM ai_training_data ORDER BY submit_time DESC";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(createMapFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 根据筛选条件获取AI训练数据
     * @param filter "all" - 全部, "trained" - 已训练, "untrained" - 未训练
     */
    public List<Map<String, Object>> getTrainingDataByFilter(String filter) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql;

        if ("trained".equals(filter)) {
            sql = "SELECT * FROM ai_training_data WHERE is_used_for_training = 1 ORDER BY submit_time DESC";
        } else if ("untrained".equals(filter)) {
            sql = "SELECT * FROM ai_training_data WHERE is_used_for_training = 0 ORDER BY submit_time DESC";
        } else {
            sql = "SELECT * FROM ai_training_data ORDER BY submit_time DESC";
        }

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(createMapFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 根据关键词搜索AI训练数据
     */
    public List<Map<String, Object>> searchTrainingData(String keyword, String filter) {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM ai_training_data WHERE 1=1 ");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sqlBuilder.append("AND (original_result LIKE ? OR correct_result LIKE ? OR image_path LIKE ?) ");
        }

        if ("trained".equals(filter)) {
            sqlBuilder.append("AND is_used_for_training = 1 ");
        } else if ("untrained".equals(filter)) {
            sqlBuilder.append("AND is_used_for_training = 0 ");
        }

        sqlBuilder.append("ORDER BY submit_time DESC");

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString())) {

            if (keyword != null && !keyword.trim().isEmpty()) {
                String likeKeyword = "%" + keyword.trim() + "%";
                pstmt.setString(1, likeKeyword);
                pstmt.setString(2, likeKeyword);
                pstmt.setString(3, likeKeyword);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(createMapFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 获取统计数据
     */
    public Map<String, Integer> getStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", 0);
        stats.put("trained", 0);
        stats.put("untrained", 0);
        stats.put("pending", 0);

        String sql = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN is_used_for_training = 1 THEN 1 ELSE 0 END) as trained, " +
                "SUM(CASE WHEN is_used_for_training = 0 THEN 1 ELSE 0 END) as untrained, " +
                "SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending " +
                "FROM ai_training_data";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                stats.put("total", rs.getInt("total"));
                stats.put("trained", rs.getInt("trained"));
                stats.put("untrained", rs.getInt("untrained"));
                stats.put("pending", rs.getInt("pending"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    /**
     * 根据ID获取单条数据
     */
    public Map<String, Object> getTrainingDataById(int id) {
        String sql = "SELECT * FROM ai_training_data WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return createMapFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 更新训练状态
     */
    public boolean updateTrainingStatus(int id, int isUsed) {
        String sql = "UPDATE ai_training_data SET is_used_for_training = ?, used_for_training_time = NOW() WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, isUsed);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 从ResultSet创建Map
     */
    private Map<String, Object> createMapFromResultSet(ResultSet rs) throws SQLException {
        Map<String, Object> map = new HashMap<>();
        map.put("id", rs.getInt("id"));
        map.put("image_path", rs.getString("image_path"));
        map.put("original_result", rs.getString("original_result"));
        map.put("correct_result", rs.getString("correct_result"));
        map.put("user_id", rs.getInt("user_id"));
        map.put("submit_time", rs.getTimestamp("submit_time"));
        map.put("is_used_for_training", rs.getInt("is_used_for_training"));
        map.put("used_for_training_time", rs.getTimestamp("used_for_training_time"));
        map.put("bbox_x", rs.getDouble("bbox_x"));
        map.put("bbox_y", rs.getDouble("bbox_y"));
        map.put("bbox_width", rs.getDouble("bbox_width"));
        map.put("bbox_height", rs.getDouble("bbox_height"));
        map.put("status", rs.getString("status"));
        map.put("admin_note", rs.getString("admin_note"));
        map.put("created_at", rs.getTimestamp("created_at"));
        map.put("updated_at", rs.getTimestamp("updated_at"));
        return map;
    }
}
