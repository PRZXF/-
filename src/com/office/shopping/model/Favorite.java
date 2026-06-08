package com.office.shopping.model;

import java.util.Date;

/**
 * 用户收藏模型类
 * <p>
 * 用于表示用户的商品收藏信息，记录用户与商品的收藏关系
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
     * 商品ID，外键关联商品表
     */
    private int productId;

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
     * 构造方法
     *
     * @param userId    用户ID
     * @param productId 商品ID
     */
    public Favorite(int userId, int productId) {
        this.userId = userId;
        this.productId = productId;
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
