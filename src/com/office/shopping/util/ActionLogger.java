package com.office.shopping.util;

import com.office.shopping.model.User;

import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 操作日志工具类
 * 用于记录用户按钮操作、登录、退出等行为
 * 支持文件日志和数据库日志双重记录
 * 使用存储过程调用sys_data表记录数据变更
 */
public class ActionLogger {

    private static final String LOG_DIR = "src/com/office/shopping/data/";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final SimpleDateFormat FILE_DATE_FORMAT = new SimpleDateFormat("yyyyMMdd");

    // 数据库日志相关常量
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/office_shopping?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "123456";

    // 操作类型常量
    public static final String ACTION_LOGIN = "login";
    public static final String ACTION_LOGOUT = "logout";
    public static final String ACTION_BUTTON = "button";
    public static final String ACTION_ORDER = "order";
    public static final String ACTION_PRODUCT = "product";
    public static final String ACTION_COUPON = "coupon";
    public static final String ACTION_MESSAGE = "message";
    public static final String ACTION_CAROUSEL = "carousel";
    public static final String ACTION_OTHER = "other";

    // sys_data表操作类型常量
    public static final String OPERATION_ADD = "添加";
    public static final String OPERATION_MODIFY = "修改";
    public static final String OPERATION_REGISTER = "注册";

    /**
     * 记录登录日志
     * 
     * @param user 用户对象
     */
    public static void logLogin(User user) {
        String logContent = String.format("用户ID%d登录了系统，用户类型为：%s，时间：%s",
                user.getId(),
                getUserTypeDesc(user.getRole()),
                DATE_FORMAT.format(new Date()));
        writeLog(user, ACTION_LOGIN, "用户登录", logContent, "无", "无", true);
    }

    /**
     * 记录退出登录日志
     * 
     * @param user 用户对象
     */
    public static void logLogout(User user) {
        String logContent = String.format("用户ID%d退出了系统，用户类型为：%s，时间：%s",
                user.getId(),
                getUserTypeDesc(user.getRole()),
                DATE_FORMAT.format(new Date()));
        writeLog(user, ACTION_LOGOUT, "用户退出", logContent, "无", "无", true);
    }

    /**
     * 记录按钮操作日志
     * 
     * @param user       用户对象
     * @param buttonName 按钮名称
     * @param success    是否成功
     * @param beforeData 修改前的数据（创建时为"无"）
     * @param afterData  修改后的数据
     */
    public static void logButtonAction(User user, String buttonName, boolean success,
            String beforeData, String afterData) {
        String logContent = String.format("[%s] 按钮：%s，操作%s，修改前：%s，修改后：%s",
                DATE_FORMAT.format(new Date()),
                buttonName,
                success ? "成功" : "失败",
                beforeData != null ? beforeData : "无",
                afterData != null ? afterData : "无");
        writeLog(user, ACTION_BUTTON, buttonName, logContent, beforeData, afterData, success);
    }

    /**
     * 记录按钮操作日志（简化版，无前后数据）
     * 
     * @param user       用户对象
     * @param buttonName 按钮名称
     * @param success    是否成功
     */
    public static void logButtonAction(User user, String buttonName, boolean success) {
        logButtonAction(user, buttonName, success, "无", "无");
    }

    /**
     * 记录操作日志（通用方法）
     * 
     * @param user        用户对象
     * @param actionType  操作类型
     * @param actionName  操作名称
     * @param description 描述
     * @param beforeData  操作前数据
     * @param afterData   操作后数据
     * @param success     是否成功
     */
    public static void logAction(User user, String actionType, String actionName,
            String description, String beforeData, String afterData, boolean success) {
        writeLog(user, actionType, actionName, description, beforeData, afterData, success);
    }

    /**
     * 记录数据变更日志（使用存储过程）
     * 
     * @param user          用户对象
     * @param tableName     表名
     * @param beforeData    修改前数据
     * @param afterData     修改后数据
     * @param operationType 操作类型（注册/添加/修改）
     */
    public static void logDataChange(User user, String tableName, String beforeData,
            String afterData, String operationType) {
        // 1. 写入文件日志
        String logContent = String.format("[%s] 用户ID:%d 操作表:%s，操作类型:%s，修改前：%s，修改后：%s",
                DATE_FORMAT.format(new Date()),
                user.getId(),
                tableName,
                operationType,
                beforeData != null ? beforeData : "无",
                afterData != null ? afterData : "无");
        writeFileLog(user, logContent);

        // 2. 调用存储过程写入sys_data表
        writeSysDataLog(user.getId(), tableName, beforeData, afterData, operationType);
    }

    /**
     * 写入日志（文件+数据库）
     * 
     * @param user        用户对象
     * @param actionType  操作类型
     * @param actionName  操作名称
     * @param description 描述
     * @param beforeData  操作前数据
     * @param afterData   操作后数据
     * @param success     是否成功
     */
    private static void writeLog(User user, String actionType, String actionName,
            String description, String beforeData, String afterData, boolean success) {
        // 1. 写入文件日志
        writeFileLog(user, description);

        // 2. 调用存储过程写入sys_data表
        // 根据actionType判断操作类型
        String operationType = determineOperationType(actionType);
        if (operationType != null) {
            writeSysDataLog(user.getId(), determineTableName(actionType, actionName), beforeData, afterData,
                    operationType);
        }
    }

    /**
     * 写入文件日志
     * 
     * @param user       用户对象
     * @param logContent 日志内容
     */
    private static void writeFileLog(User user, String logContent) {
        // 确保目录存在
        File dir = new File(LOG_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成文件名：用户id-用户类型_日期.txt
        String fileName = String.format("%d-%s_%s.txt",
                user.getId(),
                user.getRole(),
                FILE_DATE_FORMAT.format(new Date()));

        File logFile = new File(LOG_DIR + fileName);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            // 写入日志内容
            writer.write(logContent);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 调用存储过程写入sys_data表
     * 
     * @param userId        用户ID
     * @param tableName     表名
     * @param beforeData    修改前数据
     * @param afterData     修改后数据
     * @param operationType 操作类型
     */
    private static void writeSysDataLog(int userId, String tableName, String beforeData,
            String afterData, String operationType) {
        Connection conn = null;
        CallableStatement cstmt = null;

        try {
            // 加载数据库驱动
            Class.forName(DB_DRIVER);

            // 获取数据库连接
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            // 调用存储过程
            String sql = "{CALL add_action_log(?, ?, ?, ?, ?)}";
            cstmt = conn.prepareCall(sql);

            cstmt.setInt(1, userId);
            cstmt.setString(2, tableName);
            cstmt.setString(3, beforeData != null ? beforeData : "无");
            cstmt.setString(4, afterData != null ? afterData : "无");
            cstmt.setString(5, operationType);

            cstmt.execute();

        } catch (ClassNotFoundException e) {
            System.out.println("数据库驱动未找到，跳过sys_data日志记录");
        } catch (SQLException e) {
            System.out.println("sys_data日志记录失败: " + e.getMessage());
            // 不打印堆栈，避免日志过多
        } finally {
            // 关闭资源
            try {
                if (cstmt != null)
                    cstmt.close();
                if (conn != null)
                    conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 根据actionType判断操作类型
     */
    private static String determineOperationType(String actionType) {
        switch (actionType) {
            case ACTION_LOGIN:
            case ACTION_LOGOUT:
                return null; // 登录退出不记录到sys_data
            case ACTION_BUTTON:
                return OPERATION_MODIFY;
            case ACTION_ORDER:
                return OPERATION_MODIFY;
            case ACTION_PRODUCT:
                return OPERATION_MODIFY;
            case ACTION_COUPON:
                return OPERATION_MODIFY;
            case ACTION_MESSAGE:
                return OPERATION_ADD;
            case ACTION_CAROUSEL:
                return OPERATION_MODIFY;
            default:
                return OPERATION_MODIFY;
        }
    }

    /**
     * 根据actionType和actionName判断表名
     */
    private static String determineTableName(String actionType, String actionName) {
        switch (actionType) {
            case ACTION_ORDER:
                return "orders";
            case ACTION_PRODUCT:
                return "products";
            case ACTION_COUPON:
                return "coupons";
            case ACTION_MESSAGE:
                return "messages";
            case ACTION_CAROUSEL:
                return "carousels";
            case ACTION_BUTTON:
                // 根据按钮名称判断表名
                if (actionName != null) {
                    if (actionName.contains("登录") || actionName.contains("退出")) {
                        return "users";
                    }
                    if (actionName.contains("订单")) {
                        return "orders";
                    }
                    if (actionName.contains("商品")) {
                        return "products";
                    }
                }
                return "system";
            default:
                return "system";
        }
    }

    /**
     * 获取用户类型描述
     * 
     * @param role 用户角色
     * @return 用户类型描述
     */
    private static String getUserTypeDesc(String role) {
        switch (role) {
            case "buyer":
                return "买家";
            case "seller":
                return "商家";
            case "admin":
                return "管理员";
            default:
                return "未知";
        }
    }

    /**
     * 测试数据库连接
     */
    public static void testConnection() {
        Connection conn = null;
        try {
            Class.forName(DB_DRIVER);
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("数据库连接成功！");
        } catch (ClassNotFoundException e) {
            System.out.println("数据库驱动未找到");
        } catch (SQLException e) {
            System.out.println("数据库连接失败: " + e.getMessage());
        } finally {
            try {
                if (conn != null)
                    conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}