package com.office.shopping.service;

import com.office.shopping.dao.ReviewDAO;
import com.office.shopping.model.Review;

import java.util.List;

/**
 * 评论服务类
 */
public class ReviewService {
    private ReviewDAO reviewDAO = new ReviewDAO();
    
    /**
     * 添加评论
     */
    public boolean addReview(Review review) {
        return reviewDAO.addReview(review);
    }
    
    /**
     * 根据商品ID获取评论列表
     */
    public List<Review> getReviewsByProductId(int productId) {
        return reviewDAO.getReviewsByProductId(productId);
    }
    
    /**
     * 获取商品的好评率
     */
    public double getPositiveRate(int productId) {
        return reviewDAO.getPositiveRate(productId);
    }
    
    /**
     * 获取商品的评论数量
     */
    public int getReviewCount(int productId) {
        return reviewDAO.getReviewCount(productId);
    }
    
    /**
     * 检查订单是否已评论
     */
    public boolean hasReviewed(int orderId) {
        return reviewDAO.hasReviewed(orderId);
    }
    
    /**
     * 初始化评论表
     */
    public void initReviewTable() {
        reviewDAO.createReviewTable();
    }
}
