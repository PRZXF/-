package com.office.shopping.model;

import java.sql.Timestamp;

/**
 * 系统操作日志模型类
 * 记录所有用户对数据库的内容更改
 */
public class SysData {
    private int id;
    private Timestamp operationTime;
    private Integer userId;
    private String tableName;
    private String beforeData;
    private String afterData;
    private String operationType;

    // 无参构造方法
    public SysData() {
    }

    // 带参构造方法
    public SysData(Integer userId, String tableName, String beforeData, String afterData, String operationType) {
        this.userId = userId;
        this.tableName = tableName;
        this.beforeData = beforeData;
        this.afterData = afterData;
        this.operationType = operationType;
    }

    // Getter和Setter方法
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Timestamp getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(Timestamp operationTime) {
        this.operationTime = operationTime;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getBeforeData() {
        return beforeData;
    }

    public void setBeforeData(String beforeData) {
        this.beforeData = beforeData;
    }

    public String getAfterData() {
        return afterData;
    }

    public void setAfterData(String afterData) {
        this.afterData = afterData;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    @Override
    public String toString() {
        return "SysData{" +
                "id=" + id +
                ", operationTime=" + operationTime +
                ", userId=" + userId +
                ", tableName='" + tableName + '\'' +
                ", beforeData='" + beforeData + '\'' +
                ", afterData='" + afterData + '\'' +
                ", operationType='" + operationType + '\'' +
                '}';
    }
}
