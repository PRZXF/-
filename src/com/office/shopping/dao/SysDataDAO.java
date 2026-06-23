package com.office.shopping.dao;

import com.office.shopping.model.SysData;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统操作日志数据访问对象
 */
public class SysDataDAO {

    /**
     * 添加操作日志记录
     *
     * @param sysData 系统操作日志对象
     * @return 是否添加成功
     */
    public boolean addSysData(SysData sysData) {
        String sql = "INSERT INTO sys_data (user_id, table_name, before_data, after_data, operation_type) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setObject(1, sysData.getUserId());
            pstmt.setString(2, sysData.getTableName());
            pstmt.setString(3, sysData.getBeforeData());
            pstmt.setString(4, sysData.getAfterData());
            pstmt.setString(5, sysData.getOperationType());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 根据用户ID查询操作日志
     *
     * @param userId 用户ID
     * @return 操作日志列表
     */
    public List<SysData> getSysDataByUserId(int userId) {
        List<SysData> list = new ArrayList<>();
        String sql = "SELECT * FROM sys_data WHERE user_id = ? ORDER BY operation_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                SysData sysData = new SysData();
                sysData.setId(rs.getInt("id"));
                sysData.setOperationTime(rs.getTimestamp("operation_time"));
                sysData.setUserId(rs.getInt("user_id"));
                sysData.setTableName(rs.getString("table_name"));
                sysData.setBeforeData(rs.getString("before_data"));
                sysData.setAfterData(rs.getString("after_data"));
                sysData.setOperationType(rs.getString("operation_type"));
                list.add(sysData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 查询所有操作日志
     *
     * @return 操作日志列表
     */
    public List<SysData> getAllSysData() {
        List<SysData> list = new ArrayList<>();
        String sql = "SELECT * FROM sys_data ORDER BY operation_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                SysData sysData = new SysData();
                sysData.setId(rs.getInt("id"));
                sysData.setOperationTime(rs.getTimestamp("operation_time"));
                sysData.setUserId(rs.getInt("user_id"));
                sysData.setTableName(rs.getString("table_name"));
                sysData.setBeforeData(rs.getString("before_data"));
                sysData.setAfterData(rs.getString("after_data"));
                sysData.setOperationType(rs.getString("operation_type"));
                list.add(sysData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 根据表名查询操作日志
     *
     * @param tableName 表名
     * @return 操作日志列表
     */
    public List<SysData> getSysDataByTableName(String tableName) {
        List<SysData> list = new ArrayList<>();
        String sql = "SELECT * FROM sys_data WHERE table_name = ? ORDER BY operation_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tableName);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                SysData sysData = new SysData();
                sysData.setId(rs.getInt("id"));
                sysData.setOperationTime(rs.getTimestamp("operation_time"));
                sysData.setUserId(rs.getInt("user_id"));
                sysData.setTableName(rs.getString("table_name"));
                sysData.setBeforeData(rs.getString("before_data"));
                sysData.setAfterData(rs.getString("after_data"));
                sysData.setOperationType(rs.getString("operation_type"));
                list.add(sysData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 根据操作类型查询操作日志
     *
     * @param operationType 操作类型（注册、添加、修改）
     * @return 操作日志列表
     */
    public List<SysData> getSysDataByOperationType(String operationType) {
        List<SysData> list = new ArrayList<>();
        String sql = "SELECT * FROM sys_data WHERE operation_type = ? ORDER BY operation_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, operationType);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                SysData sysData = new SysData();
                sysData.setId(rs.getInt("id"));
                sysData.setOperationTime(rs.getTimestamp("operation_time"));
                sysData.setUserId(rs.getInt("user_id"));
                sysData.setTableName(rs.getString("table_name"));
                sysData.setBeforeData(rs.getString("before_data"));
                sysData.setAfterData(rs.getString("after_data"));
                sysData.setOperationType(rs.getString("operation_type"));
                list.add(sysData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 分页获取所有操作日志
     *
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页数量
     * @return 操作日志列表
     */
    public List<SysData> getAllSysDataWithPage(int pageNum, int pageSize) {
        List<SysData> list = new ArrayList<>();
        String sql = "SELECT * FROM sys_data ORDER BY operation_time DESC LIMIT ?, ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, (pageNum - 1) * pageSize);
            pstmt.setInt(2, pageSize);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                SysData sysData = new SysData();
                sysData.setId(rs.getInt("id"));
                sysData.setOperationTime(rs.getTimestamp("operation_time"));
                sysData.setUserId(rs.getInt("user_id"));
                sysData.setTableName(rs.getString("table_name"));
                sysData.setBeforeData(rs.getString("before_data"));
                sysData.setAfterData(rs.getString("after_data"));
                sysData.setOperationType(rs.getString("operation_type"));
                list.add(sysData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 分页获取指定操作类型的日志
     *
     * @param operationType 操作类型
     * @param pageNum       页码（从1开始）
     * @param pageSize      每页数量
     * @return 操作日志列表
     */
    public List<SysData> getSysDataByOperationTypeWithPage(String operationType, int pageNum, int pageSize) {
        List<SysData> list = new ArrayList<>();
        String sql = "SELECT * FROM sys_data WHERE operation_type = ? ORDER BY operation_time DESC LIMIT ?, ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, operationType);
            pstmt.setInt(2, (pageNum - 1) * pageSize);
            pstmt.setInt(3, pageSize);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                SysData sysData = new SysData();
                sysData.setId(rs.getInt("id"));
                sysData.setOperationTime(rs.getTimestamp("operation_time"));
                sysData.setUserId(rs.getInt("user_id"));
                sysData.setTableName(rs.getString("table_name"));
                sysData.setBeforeData(rs.getString("before_data"));
                sysData.setAfterData(rs.getString("after_data"));
                sysData.setOperationType(rs.getString("operation_type"));
                list.add(sysData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 搜索操作日志（支持用户ID、表名搜索）
     *
     * @param keyword  搜索关键词
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页数量
     * @return 操作日志列表
     */
    public List<SysData> searchSysData(String keyword, int pageNum, int pageSize) {
        List<SysData> list = new ArrayList<>();
        String sql = "SELECT * FROM sys_data WHERE user_id LIKE ? OR table_name LIKE ? ORDER BY operation_time DESC LIMIT ?, ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setInt(3, (pageNum - 1) * pageSize);
            pstmt.setInt(4, pageSize);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                SysData sysData = new SysData();
                sysData.setId(rs.getInt("id"));
                sysData.setOperationTime(rs.getTimestamp("operation_time"));
                sysData.setUserId(rs.getInt("user_id"));
                sysData.setTableName(rs.getString("table_name"));
                sysData.setBeforeData(rs.getString("before_data"));
                sysData.setAfterData(rs.getString("after_data"));
                sysData.setOperationType(rs.getString("operation_type"));
                list.add(sysData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 获取日志总数
     *
     * @return 日志总数
     */
    public int getSysDataCount() {
        String sql = "SELECT COUNT(*) FROM sys_data";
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
     * 获取指定操作类型的日志数量
     *
     * @param operationType 操作类型
     * @return 日志数量
     */
    public int getSysDataCountByOperationType(String operationType) {
        String sql = "SELECT COUNT(*) FROM sys_data WHERE operation_type = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, operationType);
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
     * @return 日志数量
     */
    public int searchSysDataCount(String keyword) {
        String sql = "SELECT COUNT(*) FROM sys_data WHERE user_id LIKE ? OR table_name LIKE ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
