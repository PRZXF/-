package com.office.shopping.dao;

import com.office.shopping.model.ExceptionRecord;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 异常记录数据访问对象
 * <p>
 * 负责异常记录相关的数据库操作
 * </p>
 */
public class ExceptionRecordDAO {
    /**
     * 添加异常记录
     * 
     * @param record 异常记录对象
     * @return 是否添加成功
     */
    public boolean addExceptionRecord(ExceptionRecord record) {
        String sql = "INSERT INTO exception_records (exception_type, exception_time, buyer_id, product_id, seller_id, order_id, exception_reason) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getExceptionType());
            pstmt.setTimestamp(2, record.getExceptionTime());
            pstmt.setObject(3, record.getBuyerId());
            pstmt.setObject(4, record.getProductId());
            pstmt.setObject(5, record.getSellerId());
            pstmt.setObject(6, record.getOrderId());
            pstmt.setString(7, record.getExceptionReason());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 根据ID获取异常记录
     * 
     * @param id 异常ID
     * @return 异常记录对象，不存在返回null
     */
    public ExceptionRecord getExceptionRecordById(int id) {
        String sql = "SELECT * FROM exception_records WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return createExceptionRecordFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取所有异常记录
     * 
     * @return 异常记录列表
     */
    public List<ExceptionRecord> getAllExceptionRecords() {
        List<ExceptionRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM exception_records ORDER BY exception_time DESC";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(createExceptionRecordFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    /**
     * 根据异常类型获取异常记录
     * 
     * @param exceptionType 异常类型
     * @return 异常记录列表
     */
    public List<ExceptionRecord> getExceptionRecordsByType(String exceptionType) {
        List<ExceptionRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM exception_records WHERE exception_type = ? ORDER BY exception_time DESC";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, exceptionType);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(createExceptionRecordFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    /**
     * 根据买家ID获取异常记录
     * 
     * @param buyerId 买家ID
     * @return 异常记录列表
     */
    public List<ExceptionRecord> getExceptionRecordsByBuyerId(int buyerId) {
        List<ExceptionRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM exception_records WHERE buyer_id = ? ORDER BY exception_time DESC";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, buyerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(createExceptionRecordFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    /**
     * 根据订单ID获取异常记录
     * 
     * @param orderId 订单ID
     * @return 异常记录列表
     */
    public List<ExceptionRecord> getExceptionRecordsByOrderId(int orderId) {
        List<ExceptionRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM exception_records WHERE order_id = ? ORDER BY exception_time DESC";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(createExceptionRecordFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    /**
     * 更新异常记录
     * 
     * @param record 异常记录对象
     * @return 是否更新成功
     */
    public boolean updateExceptionRecord(ExceptionRecord record) {
        String sql = "UPDATE exception_records SET exception_type = ?, exception_time = ?, buyer_id = ?, " +
                     "product_id = ?, seller_id = ?, order_id = ?, exception_reason = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getExceptionType());
            pstmt.setTimestamp(2, record.getExceptionTime());
            pstmt.setObject(3, record.getBuyerId());
            pstmt.setObject(4, record.getProductId());
            pstmt.setObject(5, record.getSellerId());
            pstmt.setObject(6, record.getOrderId());
            pstmt.setString(7, record.getExceptionReason());
            pstmt.setInt(8, record.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 删除异常记录
     * 
     * @param id 异常ID
     * @return 是否删除成功
     */
    public boolean deleteExceptionRecord(int id) {
        String sql = "DELETE FROM exception_records WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 从结果集创建异常记录对象
     * 
     * @param rs 结果集
     * @return 异常记录对象
     * @throws SQLException SQL异常
     */
    private ExceptionRecord createExceptionRecordFromResultSet(ResultSet rs) throws SQLException {
        ExceptionRecord record = new ExceptionRecord();
        record.setId(rs.getInt("id"));
        record.setExceptionType(rs.getString("exception_type"));
        record.setExceptionTime(rs.getTimestamp("exception_time"));
        record.setBuyerId(rs.getObject("buyer_id") != null ? rs.getInt("buyer_id") : null);
        record.setProductId(rs.getObject("product_id") != null ? rs.getInt("product_id") : null);
        record.setSellerId(rs.getObject("seller_id") != null ? rs.getInt("seller_id") : null);
        record.setOrderId(rs.getObject("order_id") != null ? rs.getInt("order_id") : null);
        record.setExceptionReason(rs.getString("exception_reason"));
        return record;
    }
}
