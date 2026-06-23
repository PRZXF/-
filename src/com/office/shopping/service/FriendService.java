package com.office.shopping.service;

import com.office.shopping.dao.FriendDAO;
import com.office.shopping.model.User;

import java.util.List;

/**
 * 好友服务类
 */
public class FriendService {

    private FriendDAO friendDAO = new FriendDAO();

    /**
     * 添加好友请求
     */
    public int addFriend(int userId, int friendId) {
        return friendDAO.addFriend(userId, friendId);
    }

    /**
     * 接受好友请求
     */
    public boolean acceptFriend(int userId, int friendId) {
        return friendDAO.acceptFriend(userId, friendId);
    }

    /**
     * 拒绝好友请求
     */
    public boolean rejectFriend(int userId, int friendId) {
        return friendDAO.rejectFriend(userId, friendId);
    }

    /**
     * 删除好友
     */
    public boolean deleteFriend(int userId, int friendId) {
        return friendDAO.deleteFriend(userId, friendId);
    }

    /**
     * 获取用户的好友列表
     */
    public List<User> getFriends(int userId) {
        return friendDAO.getFriends(userId);
    }

    /**
     * 获取待处理的好友请求
     */
    public List<User> getPendingRequests(int userId) {
        return friendDAO.getPendingRequests(userId);
    }

    /**
     * 检查是否已经是好友
     */
    public boolean isFriend(int userId, int friendId) {
        return friendDAO.isFriend(userId, friendId);
    }

    /**
     * 获取好友关系状态
     */
    public String getFriendStatus(int userId, int friendId) {
        return friendDAO.getFriendStatus(userId, friendId);
    }
}
