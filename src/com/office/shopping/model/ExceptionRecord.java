package com.office.shopping.model; // 声明包名

import java.sql.Timestamp; // 导入Timestamp类

/**
 * 异常记录模型类
 * 用于记录系统中的各种异常情况
 */
public class ExceptionRecord { // 定义ExceptionRecord类
    /**
     * 异常ID，自增主键
     */
    private int id; // 异常ID字段

    /**
     * 异常类型（中文）
     */
    private String exceptionType; // 异常类型字段

    /**
     * 异常时间
     */
    private Timestamp exceptionTime; // 异常时间字段

    /**
     * 异常相关买家ID（可为空）
     */
    private Integer buyerId; // 买家ID字段

    /**
     * 异常相关商品ID（可为空）
     */
    private Integer productId; // 商品ID字段

    /**
     * 异常相关商家ID（可为空）
     */
    private Integer sellerId; // 商家ID字段

    /**
     * 异常相关订单ID（可为空）
     */
    private Integer orderId; // 订单ID字段

    /**
     * 异常原因（中文，可很长）
     */
    private String exceptionReason; // 异常原因字段

    /**
     * 默认构造方法
     */
    public ExceptionRecord() { // 默认无参构造方法
    }

    /**
     * 完整构造方法
     * 
     * @param id              异常ID
     * @param exceptionType   异常类型
     * @param exceptionTime   异常时间
     * @param buyerId         买家ID
     * @param productId       商品ID
     * @param sellerId        商家ID
     * @param orderId         订单ID
     * @param exceptionReason 异常原因
     */
    public ExceptionRecord(int id, String exceptionType, Timestamp exceptionTime, Integer buyerId, 
                          Integer productId, Integer sellerId, Integer orderId, String exceptionReason) {
        this.id = id;
        this.exceptionType = exceptionType;
        this.exceptionTime = exceptionTime;
        this.buyerId = buyerId;
        this.productId = productId;
        this.sellerId = sellerId;
        this.orderId = orderId;
        this.exceptionReason = exceptionReason;
    }

    /**
     * 获取异常ID
     * 
     * @return 异常ID
     */
    public int getId() { // 获取异常ID方法
        return id; // 返回异常ID
    }

    /**
     * 设置异常ID
     * 
     * @param id 异常ID
     */
    public void setId(int id) { // 设置异常ID方法
        this.id = id; // 设置异常ID
    }

    /**
     * 获取异常类型
     * 
     * @return 异常类型
     */
    public String getExceptionType() { // 获取异常类型方法
        return exceptionType; // 返回异常类型
    }

    /**
     * 设置异常类型
     * 
     * @param exceptionType 异常类型
     */
    public void setExceptionType(String exceptionType) { // 设置异常类型方法
        this.exceptionType = exceptionType; // 设置异常类型
    }

    /**
     * 获取异常时间
     * 
     * @return 异常时间
     */
    public Timestamp getExceptionTime() { // 获取异常时间方法
        return exceptionTime; // 返回异常时间
    }

    /**
     * 设置异常时间
     * 
     * @param exceptionTime 异常时间
     */
    public void setExceptionTime(Timestamp exceptionTime) { // 设置异常时间方法
        this.exceptionTime = exceptionTime; // 设置异常时间
    }

    /**
     * 获取买家ID
     * 
     * @return 买家ID
     */
    public Integer getBuyerId() { // 获取买家ID方法
        return buyerId; // 返回买家ID
    }

    /**
     * 设置买家ID
     * 
     * @param buyerId 买家ID
     */
    public void setBuyerId(Integer buyerId) { // 设置买家ID方法
        this.buyerId = buyerId; // 设置买家ID
    }

    /**
     * 获取商品ID
     * 
     * @return 商品ID
     */
    public Integer getProductId() { // 获取商品ID方法
        return productId; // 返回商品ID
    }

    /**
     * 设置商品ID
     * 
     * @param productId 商品ID
     */
    public void setProductId(Integer productId) { // 设置商品ID方法
        this.productId = productId; // 设置商品ID
    }

    /**
     * 获取商家ID
     * 
     * @return 商家ID
     */
    public Integer getSellerId() { // 获取商家ID方法
        return sellerId; // 返回商家ID
    }

    /**
     * 设置商家ID
     * 
     * @param sellerId 商家ID
     */
    public void setSellerId(Integer sellerId) { // 设置商家ID方法
        this.sellerId = sellerId; // 设置商家ID
    }

    /**
     * 获取订单ID
     * 
     * @return 订单ID
     */
    public Integer getOrderId() { // 获取订单ID方法
        return orderId; // 返回订单ID
    }

    /**
     * 设置订单ID
     * 
     * @param orderId 订单ID
     */
    public void setOrderId(Integer orderId) { // 设置订单ID方法
        this.orderId = orderId; // 设置订单ID
    }

    /**
     * 获取异常原因
     * 
     * @return 异常原因
     */
    public String getExceptionReason() { // 获取异常原因方法
        return exceptionReason; // 返回异常原因
    }

    /**
     * 设置异常原因
     * 
     * @param exceptionReason 异常原因
     */
    public void setExceptionReason(String exceptionReason) { // 设置异常原因方法
        this.exceptionReason = exceptionReason; // 设置异常原因
    }
}
