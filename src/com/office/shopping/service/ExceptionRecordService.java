package com.office.shopping.service; // 声明包名

import com.office.shopping.dao.ExceptionRecordDAO; // 导入异常记录数据访问对象
import com.office.shopping.model.ExceptionRecord; // 导入异常记录模型类
import java.util.List;

/**
 * 异常记录服务类
 * <p>
 * 负责异常记录相关的业务逻辑
 * </p>
 */
public class ExceptionRecordService { // 定义异常记录服务类
    /**
     * 异常记录数据访问对象
     */
    private ExceptionRecordDAO exceptionRecordDAO = new ExceptionRecordDAO(); // 异常记录数据访问对象

    /**
     * 添加异常记录
     * 
     * @param record 异常记录对象
     * @return 是否添加成功
     */
    public boolean addExceptionRecord(ExceptionRecord record) { // 添加异常记录方法
        return exceptionRecordDAO.addExceptionRecord(record); // 调用DAO添加异常记录
    }

    /**
     * 根据ID获取异常记录
     * 
     * @param id 异常ID
     * @return 异常记录对象，不存在返回null
     */
    public ExceptionRecord getExceptionRecordById(int id) { // 根据ID获取异常记录方法
        return exceptionRecordDAO.getExceptionRecordById(id); // 调用DAO按ID查询异常记录
    }

    /**
     * 获取所有异常记录
     * 
     * @return 异常记录列表
     */
    public List<ExceptionRecord> getAllExceptionRecords() { // 获取所有异常记录方法
        return exceptionRecordDAO.getAllExceptionRecords(); // 调用DAO获取所有异常记录
    }

    /**
     * 根据异常类型获取异常记录
     * 
     * @param exceptionType 异常类型
     * @return 异常记录列表
     */
    public List<ExceptionRecord> getExceptionRecordsByType(String exceptionType) { // 根据类型获取异常记录方法
        return exceptionRecordDAO.getExceptionRecordsByType(exceptionType); // 调用DAO按类型查询异常记录
    }

    /**
     * 根据买家ID获取异常记录
     * 
     * @param buyerId 买家ID
     * @return 异常记录列表
     */
    public List<ExceptionRecord> getExceptionRecordsByBuyerId(int buyerId) { // 根据买家ID获取异常记录方法
        return exceptionRecordDAO.getExceptionRecordsByBuyerId(buyerId); // 调用DAO按买家ID查询异常记录
    }

    /**
     * 根据订单ID获取异常记录
     * 
     * @param orderId 订单ID
     * @return 异常记录列表
     */
    public List<ExceptionRecord> getExceptionRecordsByOrderId(int orderId) { // 根据订单ID获取异常记录方法
        return exceptionRecordDAO.getExceptionRecordsByOrderId(orderId); // 调用DAO按订单ID查询异常记录
    }

    /**
     * 更新异常记录
     * 
     * @param record 异常记录对象
     * @return 是否更新成功
     */
    public boolean updateExceptionRecord(ExceptionRecord record) { // 更新异常记录方法
        return exceptionRecordDAO.updateExceptionRecord(record); // 调用DAO更新异常记录
    }

    /**
     * 删除异常记录
     * 
     * @param id 异常ID
     * @return 是否删除成功
     */
    public boolean deleteExceptionRecord(int id) { // 删除异常记录方法
        return exceptionRecordDAO.deleteExceptionRecord(id); // 调用DAO删除异常记录
    }

    /**
     * 创建异常记录的便捷方法
     * 
     * @param exceptionType   异常类型
     * @param buyerId         买家ID（可为null）
     * @param productId       商品ID（可为null）
     * @param sellerId        商家ID（可为null）
     * @param orderId         订单ID（可为null）
     * @param exceptionReason 异常原因
     * @return 是否添加成功
     */
    public boolean createExceptionRecord(String exceptionType, Integer buyerId, Integer productId, 
                                        Integer sellerId, Integer orderId, String exceptionReason) {
        ExceptionRecord record = new ExceptionRecord();
        record.setExceptionType(exceptionType);
        record.setExceptionTime(new java.sql.Timestamp(System.currentTimeMillis()));
        record.setBuyerId(buyerId);
        record.setProductId(productId);
        record.setSellerId(sellerId);
        record.setOrderId(orderId);
        record.setExceptionReason(exceptionReason);
        return addExceptionRecord(record);
    }
}
