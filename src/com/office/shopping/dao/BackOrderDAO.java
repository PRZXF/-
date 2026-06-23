package com.office.shopping.dao;

import com.office.shopping.model.BackOrder;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 追货数据访问对象
 * <p>
 * 提供追货记录的数据库操作
 * </p>
 */
public class BackOrderDAO {
    
    /**
     * 添加追货记录
     * 
     * @param buyerId   买家用户ID
     * @param productId 商品ID
     * @return 是否添加成功
     */
    public boolean addBackOrder(int buyerId, int productId) {
        // 检查是否已存在待处理的追货记录
        if (hasBackOrder(buyerId, productId)) {
            return false;
        }
        
        String sql = "INSERT INTO back_orders (buyer_id, product_id, create_time, status) VALUES (?, ?, NOW(), 'pending')";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, buyerId);
            pstmt.setInt(2, productId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 检查是否已存在待处理的追货记录
     * 
     * @param buyerId   买家用户ID
     * @param productId 商品ID
     * @return 是否存在
     */
    public boolean hasBackOrder(int buyerId, int productId) {
        String sql = "SELECT COUNT(*) FROM back_orders WHERE buyer_id = ? AND product_id = ? AND status = 'pending'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, buyerId);
            pstmt.setInt(2, productId);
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
     * 获取买家的所有追货记录
     * 
     * @param buyerId 买家用户ID
     * @return 追货记录列表
     */
    public List<BackOrder> getBackOrdersByBuyer(int buyerId) {
        List<BackOrder> list = new ArrayList<>();
        String sql = "SELECT * FROM back_orders WHERE buyer_id = ? ORDER BY create_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, buyerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                BackOrder bo = new BackOrder();
                bo.setId(rs.getInt("id"));
                bo.setBuyerId(rs.getInt("buyer_id"));
                bo.setProductId(rs.getInt("product_id"));
                bo.setCreateTime(rs.getTimestamp("create_time"));
                bo.setStatus(rs.getString("status"));
                list.add(bo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    /**
     * 获取商品的所有追货记录（供商家查看）
     * 
     * @param productId 商品ID
     * @return 追货记录列表
     */
    public List<BackOrder> getBackOrdersByProduct(int productId) {
        List<BackOrder> list = new ArrayList<>();
        String sql = "SELECT * FROM back_orders WHERE product_id = ? ORDER BY create_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                BackOrder bo = new BackOrder();
                bo.setId(rs.getInt("id"));
                bo.setBuyerId(rs.getInt("buyer_id"));
                bo.setProductId(rs.getInt("product_id"));
                bo.setCreateTime(rs.getTimestamp("create_time"));
                bo.setStatus(rs.getString("status"));
                list.add(bo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    /**
     * 删除追货记录
     * 
     * @param id 追货记录ID
     * @return 是否删除成功
     */
    public boolean deleteBackOrder(int id) {
        String sql = "DELETE FROM back_orders WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 取消追货记录
     * 
     * @param buyerId   买家用户ID
     * @param productId 商品ID
     * @return 是否取消成功
     */
    public boolean cancelBackOrder(int buyerId, int productId) {
        String sql = "UPDATE back_orders SET status = 'cancelled' WHERE buyer_id = ? AND product_id = ? AND status = 'pending'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, buyerId);
            pstmt.setInt(2, productId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 获取买家的追货记录数量
     * 
     * @param buyerId 买家用户ID
     * @return 追货记录数量
     */
    public int getBackOrderCountByBuyer(int buyerId) {
        String sql = "SELECT COUNT(*) FROM back_orders WHERE buyer_id = ? AND status = 'pending'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, buyerId);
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
