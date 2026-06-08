package com.office.shopping.dao;

import com.office.shopping.model.Favorite;
import com.office.shopping.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户收藏数据访问对象
 * <p>
 * 负责用户收藏相关的数据库操作，包括添加、删除、查询用户收藏信息
 * </p>
 *
 * @author 系统开发团队
 * @version 1.0
 */
public class FavoriteDAO {

    /**
     * 添加收藏
     *
     * @param favorite 收藏对象
     * @return 成功返回收藏ID，失败返回-1
     */
    public int addFavorite(Favorite favorite) {
        String sql = "INSERT INTO favorites (user_id, product_id, create_time) VALUES (?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, favorite.getUserId());
            pstmt.setInt(2, favorite.getProductId());
            pstmt.setTimestamp(3, new Timestamp(favorite.getCreateTime().getTime()));

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 删除收藏
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否删除成功
     */
    public boolean removeFavorite(int userId, int productId) {
        String sql = "DELETE FROM favorites WHERE user_id = ? AND product_id = ?";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, productId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 检查用户是否已收藏该商品
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否已收藏
     */
    public boolean isFavorited(int userId, int productId) {
        String sql = "SELECT COUNT(*) FROM favorites WHERE user_id = ? AND product_id = ?";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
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
     * 获取用户的收藏列表
     *
     * @param userId 用户ID
     * @return 收藏列表
     */
    public List<Favorite> getUserFavorites(int userId) {
        String sql = "SELECT * FROM favorites WHERE user_id = ? ORDER BY create_time DESC";
        List<Favorite> favorites = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Favorite favorite = new Favorite();
                favorite.setId(rs.getInt("id"));
                favorite.setUserId(rs.getInt("user_id"));
                favorite.setProductId(rs.getInt("product_id"));
                favorite.setCreateTime(rs.getTimestamp("create_time"));
                favorites.add(favorite);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return favorites;
    }

    /**
     * 获取用户收藏的商品ID列表
     *
     * @param userId 用户ID
     * @return 商品ID列表
     */
    public List<Integer> getUserFavoriteProductIds(int userId) {
        String sql = "SELECT product_id FROM favorites WHERE user_id = ? ORDER BY create_time DESC";
        List<Integer> productIds = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                productIds.add(rs.getInt("product_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return productIds;
    }

    /**
     * 获取用户收藏数量
     *
     * @param userId 用户ID
     * @return 收藏数量
     */
    public int getUserFavoriteCount(int userId) {
        String sql = "SELECT COUNT(*) FROM favorites WHERE user_id = ?";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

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
