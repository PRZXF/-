package com.office.shopping.dao;

import com.office.shopping.model.Carousel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CarouselDAO {

    public int addCarousel(Carousel carousel) {
        String sql = "INSERT INTO carousels (name, image_path, status, description, sort_order, create_time, update_time) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, carousel.getName());
            stmt.setString(2, carousel.getImagePath());
            stmt.setInt(3, carousel.getStatus());
            stmt.setString(4, carousel.getDescription());
            stmt.setInt(5, carousel.getSortOrder());
            stmt.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
            stmt.setTimestamp(7, new Timestamp(System.currentTimeMillis()));

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean updateCarousel(Carousel carousel) {
        String sql = "UPDATE carousels SET name=?, image_path=?, status=?, description=?, sort_order=?, update_time=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, carousel.getName());
            stmt.setString(2, carousel.getImagePath());
            stmt.setInt(3, carousel.getStatus());
            stmt.setString(4, carousel.getDescription());
            stmt.setInt(5, carousel.getSortOrder());
            stmt.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
            stmt.setInt(7, carousel.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteCarousel(int id) {
        String sql = "DELETE FROM carousels WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Carousel getCarouselById(int id) {
        String sql = "SELECT * FROM carousels WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return parseCarousel(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Carousel> getAllCarousels() {
        List<Carousel> carousels = new ArrayList<>();
        String sql = "SELECT * FROM carousels ORDER BY sort_order ASC, create_time DESC";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                carousels.add(parseCarousel(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return carousels;
    }

    public List<Carousel> getActiveCarousels() {
        List<Carousel> carousels = new ArrayList<>();
        String sql = "SELECT * FROM carousels WHERE status=1 ORDER BY sort_order ASC";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                carousels.add(parseCarousel(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return carousels;
    }

    public boolean toggleStatus(int id) {
        String sql = "UPDATE carousels SET status=1-status, update_time=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Carousel parseCarousel(ResultSet rs) throws SQLException {
        Carousel carousel = new Carousel();
        carousel.setId(rs.getInt("id"));
        carousel.setName(rs.getString("name"));
        carousel.setImagePath(rs.getString("image_path"));
        carousel.setStatus(rs.getInt("status"));
        carousel.setDescription(rs.getString("description"));
        carousel.setSortOrder(rs.getInt("sort_order"));
        carousel.setCreateTime(rs.getTimestamp("create_time"));
        carousel.setUpdateTime(rs.getTimestamp("update_time"));
        return carousel;
    }
}