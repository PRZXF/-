package com.office.shopping.model;

import java.util.Date;

/**
 * 用户收藏模型类
 * <p>
 * 用于表示用户的收藏信息，支持商品收藏和店铺收藏两种类型
 * </p>
 *
 * @author 系统开发团队
 * @version 1.0
 */
public class Favorite {

    /**
     * 收藏ID，自增主键
     */
    private int id;

    /**
     * 用户ID，外键关联用户表
     */
    private int userId;

    /**
     * 商品ID，外键关联商品表（商品收藏时使用）
     */
    private int productId;

    /**
     * 店铺ID（卖家用户ID），外键关联用户表（店铺收藏时使用）
     */
    private int sellerId;

    /**
     * 收藏类型：product（商品收藏）、shop（店铺收藏）
     */
    private String type;

    /**
     * 收藏时间
     */
    private Date createTime;

    /**
     * 构造方法
     */
    public Favorite() {
    }

    /**
     * 构造方法（商品收藏）
     *
     * @param userId    用户ID
     * @param productId 商品ID
     */
    public Favorite(int userId, int productId) {
        this.userId = userId;
        this.productId = productId;
        this.type = "product";
        this.createTime = new Date();
    }

    /**
     * 构造方法（店铺收藏）
     *
     * @param userId   用户ID
     * @param sellerId 店铺ID
     * @param type     收藏类型
     */
    public Favorite(int userId, int sellerId, String type) {
        this.userId = userId;
        this.sellerId = sellerId;
        this.type = type;
        this.createTime = new Date();
    }

    /**
     * 获取收藏ID
     *
     * @return 收藏ID
     */
    public int getId() {
        return id;
    }

    /**
     * 设置收藏ID
     *
     * @param id 收藏ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 获取用户ID
     *
     * @return 用户ID
     */
    public int getUserId() {
        return userId;
    }

    /**
     * 设置用户ID
     *
     * @param userId 用户ID
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * 获取商品ID
     *
     * @return 商品ID
     */
    public int getProductId() {
        return productId;
    }

    /**
     * 设置商品ID
     *
     * @param productId 商品ID
     */
    public void setProductId(int productId) {
        this.productId = productId;
    }

    /**
     * 获取店铺ID
     *
     * @return 店铺ID
     */
    public int getSellerId() {
        return sellerId;
    }

    /**
     * 设置店铺ID
     *
     * @param sellerId 店铺ID
     */
    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
    }

    /**
     * 获取收藏类型
     *
     * @return 收藏类型
     */
    public String getType() {
        return type;
    }

    /**
     * 设置收藏类型
     *
     * @param type 收藏类型
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 获取收藏时间
     *
     * @return 收藏时间
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置收藏时间
     *
     * @param createTime 收藏时间
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
