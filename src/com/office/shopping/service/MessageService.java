package com.office.shopping.service;

import com.office.shopping.dao.MessageDAO;
import com.office.shopping.model.Message;
import com.office.shopping.model.User;

import java.sql.Timestamp;
import java.util.List;

/**
 * 消息服务类
 */
public class MessageService {

    private MessageDAO messageDAO = new MessageDAO();

    /**
     * 发送消息（使用当前时间）
     */
    public int sendMessage(int senderId, int receiverId, String content) {
        return sendMessage(senderId, receiverId, content, System.currentTimeMillis());
    }

    /**
     * 发送消息（使用指定时间）
     */
    public int sendMessage(int senderId, int receiverId, String content, long sendTime) {
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setSendTime(new Timestamp(sendTime));
        message.setRead(false);
        message.setMessageType("text");
        return messageDAO.sendMessage(message);
    }

    /**
     * 发送图片消息
     */
    public int sendImageMessage(int senderId, int receiverId, String imagePath) {
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(imagePath); // 使用content字段存储图片路径
        message.setSendTime(new Timestamp(System.currentTimeMillis()));
        message.setRead(false);
        message.setMessageType("image");
        return messageDAO.sendMessage(message);
    }

    /**
     * 获取用户的所有对话列表
     */
    public List<User> getConversations(int userId) {
        return messageDAO.getConversations(userId);
    }

    /**
     * 获取两个用户之间的消息
     */
    public List<Message> getMessagesBetweenUsers(int userId1, int userId2) {
        // 获取消息后自动标记为已读
        List<Message> messages = messageDAO.getMessagesBetweenUsers(userId1, userId2);
        for (Message message : messages) {
            if (!message.isRead()) {
                messageDAO.markAsRead(message.getId());
                message.setRead(true);
            }
        }
        return messages;
    }

    /**
     * 标记消息为已读
     */
    public void markAsRead(int messageId) {
        messageDAO.markAsRead(messageId);
    }

    /**
     * 标记与某个用户的所有消息为已读
     */
    public void markAllAsRead(int userId, int otherUserId) {
        messageDAO.markAllAsRead(userId, otherUserId);
    }

    /**
     * 获取未读消息数量
     */
    public int getUnreadCount(int userId) {
        return messageDAO.getUnreadCount(userId);
    }

    /**
     * 获取与某个用户的未读消息数量
     */
    public int getUnreadCountWithUser(int userId, int otherUserId) {
        return messageDAO.getUnreadCountWithUser(userId, otherUserId);
    }
}
