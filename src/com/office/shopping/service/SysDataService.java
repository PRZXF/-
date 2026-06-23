package com.office.shopping.service;

import com.office.shopping.dao.SysDataDAO;
import com.office.shopping.model.SysData;

import java.util.List;

/**
 * 系统操作日志服务类
 */
public class SysDataService {

    private SysDataDAO sysDataDAO = new SysDataDAO();

    /**
     * 创建操作日志记录
     *
     * @param userId        用户ID
     * @param tableName     修改的表名
     * @param beforeData    修改前的字段内容
     * @param afterData     修改后的字段内容
     * @param operationType 操作类型（注册、添加、修改）
     * @return 是否创建成功
     */
    public boolean createSysData(Integer userId, String tableName, String beforeData, 
                                 String afterData, String operationType) {
        SysData sysData = new SysData();
        sysData.setUserId(userId);
        sysData.setTableName(tableName);
        sysData.setBeforeData(beforeData);
        sysData.setAfterData(afterData);
        sysData.setOperationType(operationType);
        return sysDataDAO.addSysData(sysData);
    }

    /**
     * 根据用户ID获取操作日志
     *
     * @param userId 用户ID
     * @return 操作日志列表
     */
    public List<SysData> getSysDataByUserId(int userId) {
        return sysDataDAO.getSysDataByUserId(userId);
    }

    /**
     * 获取所有操作日志
     *
     * @return 操作日志列表
     */
    public List<SysData> getAllSysData() {
        return sysDataDAO.getAllSysData();
    }

    /**
     * 根据表名获取操作日志
     *
     * @param tableName 表名
     * @return 操作日志列表
     */
    public List<SysData> getSysDataByTableName(String tableName) {
        return sysDataDAO.getSysDataByTableName(tableName);
    }

    /**
     * 根据操作类型获取操作日志
     *
     * @param operationType 操作类型（注册、添加、修改）
     * @return 操作日志列表
     */
    public List<SysData> getSysDataByOperationType(String operationType) {
        return sysDataDAO.getSysDataByOperationType(operationType);
    }
}
