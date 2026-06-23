package com.office.shopping.model;

import java.util.Date;

/**
 * 追货记录模型类
 * <p>
 * 用于记录买家对缺货商品的追货请求
 * </p>
 */
public class BackOrder {
    
    /** 追货记录ID */
    private int id;
    
    /** 买家用户ID */
    private int buyerId;
    
    /** 商品ID */
    private int productId;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 状态：pending（待处理）、notified（已通知）、completed（已完成）、cancelled（已取消） */
    private String status;
    
    /**
     * 默认构造方法
     */
    public BackOrder() {
        this.createTime = new Date();
        this.status = "pending";
    }
    
    /**
     * 构造方法
     * 
     * @param buyerId   买家用户ID
     * @param productId 商品ID
     */
    public BackOrder(int buyerId, int productId) {
        this();
        this.buyerId = buyerId;
        this.productId = productId;
    }
    
    /**
     * 获取追货记录ID
     * 
     * @return 追货记录ID
     */
    public int getId() {
        return id;
    }
    
    /**
     * 设置追货记录ID
     * 
     * @param id 追货记录ID
     */
    public void setId(int id) {
        this.id = id;
    }
    
    /**
     * 获取买家用户ID
     * 
     * @return 买家用户ID
     */
    public int getBuyerId() {
        return buyerId;
    }
    
    /**
     * 设置买家用户ID
     * 
     * @param buyerId 买家用户ID
     */
    public void setBuyerId(int buyerId) {
        this.buyerId = buyerId;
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
     * 获取创建时间
     * 
     * @return 创建时间
     */
    public Date getCreateTime() {
        return createTime;
    }
    
    /**
     * 设置创建时间
     * 
     * @param createTime 创建时间
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    
    /**
     * 获取状态
     * 
     * @return 状态
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * 设置状态
     * 
     * @param status 状态
     */
    public void setStatus(String status) {
        this.status = status;
    }
}
