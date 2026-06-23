package com.office.shopping.dao;

import com.office.shopping.model.Message;
import com.office.shopping.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息数据访问对象
 */
public class MessageDAO {

    /**
     * 发送消息
     */
    public int sendMessage(Message message) {
        String sql = "INSERT INTO messages (sender_id, receiver_id, content, send_time, is_read, message_type) "
                +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, message.getSenderId());
            stmt.setInt(2, message.getReceiverId());
            stmt.setString(3, message.getContent());
            stmt.setTimestamp(4, message.getSendTime());
            stmt.setBoolean(5, message.isRead());
            stmt.setString(6, message.getMessageType());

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

    /**
     * 获取用户的所有对话列表（与哪些用户有过对话）
     */
    public List<User> getConversations(int userId) {
        List<User> conversations = new ArrayList<>();
        String sql = "SELECT DISTINCT u.* FROM messages m " +
                "JOIN users u ON (m.sender_id = u.id OR m.receiver_id = u.id) " +
                "WHERE (m.sender_id = ? OR m.receiver_id = ?) AND u.id != ? " +
                "ORDER BY m.send_time DESC";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setName(rs.getString("name"));
                user.setRole(rs.getString("role"));
                conversations.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conversations;
    }

    /**
     * 获取两个用户之间的消息
     */
    public List<Message> getMessagesBetweenUsers(int userId1, int userId2) {
        List<Message> messages = new ArrayList<>();
        // 使用UNION合并两个查询：先查询发送者是userId1，接收者是userId2的消息
        // 再查询发送者是userId2，接收者是userId1的消息
        // 最后按时间升序排序
        String sql = "SELECT m.*, s.username as sender_name, s.name as sender_real_name, " +
                "r.username as receiver_name, r.name as receiver_real_name " +
                "FROM messages m " +
                "JOIN users s ON m.sender_id = s.id " +
                "JOIN users r ON m.receiver_id = r.id " +
                "WHERE m.sender_id = ? AND m.receiver_id = ? " +
                "UNION ALL " +
                "SELECT m.*, s.username as sender_name, s.name as sender_real_name, " +
                "r.username as receiver_name, r.name as receiver_real_name " +
                "FROM messages m " +
                "JOIN users s ON m.sender_id = s.id " +
                "JOIN users r ON m.receiver_id = r.id " +
                "WHERE m.sender_id = ? AND m.receiver_id = ? " +
                "ORDER BY send_time ASC";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId1);
            stmt.setInt(2, userId2);
            stmt.setInt(3, userId2);
            stmt.setInt(4, userId1);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Message message = new Message();
                message.setId(rs.getInt("id"));
                message.setSenderId(rs.getInt("sender_id"));
                message.setReceiverId(rs.getInt("receiver_id"));
                message.setContent(rs.getString("content"));
                message.setSendTime(rs.getTimestamp("send_time"));
                message.setRead(rs.getBoolean("is_read"));
                message.setMessageType(rs.getString("message_type"));

                // 设置发送者信息
                User sender = new User();
                sender.setId(rs.getInt("sender_id"));
                sender.setUsername(rs.getString("sender_name"));
                sender.setName(rs.getString("sender_real_name"));
                message.setSender(sender);

                // 设置接收者信息
                User receiver = new User();
                receiver.setId(rs.getInt("receiver_id"));
                receiver.setUsername(rs.getString("receiver_name"));
                receiver.setName(rs.getString("receiver_real_name"));
                message.setReceiver(receiver);

                messages.add(message);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    /**
     * 标记消息为已读
     */
    public void markAsRead(int messageId) {
        String sql = "UPDATE messages SET is_read = true WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, messageId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 标记与某个用户的所有消息为已读
     */
    public void markAllAsRead(int userId, int otherUserId) {
        String sql = "UPDATE messages SET is_read = true WHERE sender_id = ? AND receiver_id = ?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, otherUserId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取未读消息数量
     */
    public int getUnreadCount(int userId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND is_read = false";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 获取与某个用户的未读消息数量
     */
    public int getUnreadCountWithUser(int userId, int otherUserId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE sender_id = ? AND receiver_id = ? AND is_read = false";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, otherUserId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
