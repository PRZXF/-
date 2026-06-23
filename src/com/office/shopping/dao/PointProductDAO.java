package com.office.shopping.dao;

import com.office.shopping.model.PointProduct;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 积分商品数据访问对象
 */
public class PointProductDAO {

    public List<PointProduct> getAllProducts() {
        List<PointProduct> products = new ArrayList<>();
        String sql = "SELECT * FROM point_products ORDER BY shelf_time DESC";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public List<PointProduct> searchProducts(String keyword) {
        List<PointProduct> products = new ArrayList<>();
        String sql = "SELECT * FROM point_products WHERE name LIKE ? OR description LIKE ? ORDER BY shelf_time DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String likeKeyword = "%" + keyword + "%";
            pstmt.setString(1, likeKeyword);
            pstmt.setString(2, likeKeyword);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public List<PointProduct> getProductsByCategory(String category) {
        List<PointProduct> products = new ArrayList<>();
        String sql = "SELECT * FROM point_products WHERE category = ? ORDER BY shelf_time DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public PointProduct getProductById(int id) {
        String sql = "SELECT * FROM point_products WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addProduct(PointProduct product) {
        String sql = "INSERT INTO point_products (name, description, points, stock, tags, " +
                     "category, seller_id, status, shelf_time, image_path) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setInt(3, product.getPoints());
            pstmt.setInt(4, product.getStock());
            pstmt.setString(5, product.getTags());
            pstmt.setString(6, product.getCategory());
            pstmt.setInt(7, product.getSellerId());
            pstmt.setString(8, "on_shelf");
            pstmt.setString(9, product.getImagePath());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProduct(PointProduct product) {
        String sql = "UPDATE point_products SET name=?, description=?, points=?, stock=?, " +
                     "tags=?, category=?, status=?, image_path=? WHERE id=?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setInt(3, product.getPoints());
            pstmt.setInt(4, product.getStock());
            pstmt.setString(5, product.getTags());
            pstmt.setString(6, product.getCategory());
            pstmt.setString(7, product.getStatus());
            pstmt.setString(8, product.getImagePath());
            pstmt.setInt(9, product.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteProduct(int id) {
        String sql = "DELETE FROM point_products WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE point_products SET status=?, unshelf_time=? WHERE id=?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setTimestamp(2, "off_shelf".equals(status) ? new Timestamp(System.currentTimeMillis()) : null);
            pstmt.setInt(3, id);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private PointProduct mapResultSetToProduct(ResultSet rs) throws SQLException {
        PointProduct product = new PointProduct();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPoints(rs.getInt("points"));
        product.setStock(rs.getInt("stock"));
        product.setTags(rs.getString("tags"));
        product.setCategory(rs.getString("category"));
        product.setSellerId(rs.getInt("seller_id"));
        product.setStatus(rs.getString("status"));
        product.setShelfTime(rs.getTimestamp("shelf_time"));
        product.setUnshelfTime(rs.getTimestamp("unshelf_time"));
        product.setImagePath(rs.getString("image_path"));
        return product;
    }
}
