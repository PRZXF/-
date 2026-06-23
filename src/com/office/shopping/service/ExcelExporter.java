package com.office.shopping.service;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.io.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Excel导出工具类
 * 使用Apache POI生成真正的.xlsx格式文件
 */
public class ExcelExporter {

    /**
     * 默认保存路径
     */
    private static final String DEFAULT_EXPORT_PATH = "D:\\数据库应用技术\\xlsx";

    /**
     * 导出表格数据到Excel文件
     *
     * @param model     表格模型
     * @param sheetName 工作表名称
     */
    public static void exportToExcel(TableModel model, String sheetName) {
        // 生成文件名：管理类型-日期时间.xlsx（将"列表"替换为"管理"）
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = sheetName.replace("列表", "管理") + "-" + timestamp + ".xlsx";

        // 创建保存目录
        File exportDir = new File(DEFAULT_EXPORT_PATH);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }

        // 完整文件路径
        String filePath = DEFAULT_EXPORT_PATH + "\\" + fileName;

        try {
            // 使用反射检查POI库是否可用
            Class<?> workbookClass = Class.forName("org.apache.poi.xssf.usermodel.XSSFWorkbook");
            Object workbook = workbookClass.getDeclaredConstructor().newInstance();

            // 创建工作表
            Class<?> sheetClass = Class.forName("org.apache.poi.ss.usermodel.Sheet");
            Object sheet = workbookClass.getMethod("createSheet", String.class).invoke(workbook, sheetName);

            // 写入表头
            Object headerRow = sheetClass.getMethod("createRow", int.class).invoke(sheet, 0);
            for (int col = 0; col < model.getColumnCount(); col++) {
                Object cell = headerRow.getClass().getMethod("createCell", int.class).invoke(headerRow, col);
                cell.getClass().getMethod("setCellValue", String.class).invoke(cell, model.getColumnName(col));
            }

            // 写入数据行
            for (int row = 0; row < model.getRowCount(); row++) {
                Object dataRow = sheetClass.getMethod("createRow", int.class).invoke(sheet, row + 1);
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Object cell = dataRow.getClass().getMethod("createCell", int.class).invoke(dataRow, col);
                    Object value = model.getValueAt(row, col);
                    if (value != null) {
                        String cellValue = value.toString();
                        cell.getClass().getMethod("setCellValue", String.class).invoke(cell, cellValue);
                    } else {
                        cell.getClass().getMethod("setCellValue", String.class).invoke(cell, "");
                    }
                }
            }

            // 自动调整列宽
            for (int col = 0; col < model.getColumnCount(); col++) {
                sheetClass.getMethod("autoSizeColumn", int.class).invoke(sheet, col);
            }

            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbookClass.getMethod("write", OutputStream.class).invoke(workbook, fos);
            }
            workbookClass.getMethod("close").invoke(workbook);

            // 打开保存文件夹
            openFolder(exportDir);

            JOptionPane.showMessageDialog(null,
                    "导出成功！文件已保存为:\n" + filePath,
                    "导出成功",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Apache POI库未找到！\n\n请下载以下JAR文件并添加到lib目录：\n" +
                            "1. poi-5.2.3.jar\n" +
                            "2. poi-ooxml-5.2.3.jar\n" +
                            "3. xmlbeans-5.1.1.jar\n" +
                            "4. commons-compress-1.21.jar\n" +
                            "5. commons-collections4-4.4.jar\n" +
                            "6. commons-io-2.11.0.jar\n" +
                            "7. log4j-api-2.17.1.jar\n" +
                            "8. log4j-core-2.17.1.jar\n\n" +
                            "下载地址：https://poi.apache.org/download.html",
                    "缺少依赖库",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "导出失败: " + e.getMessage(),
                    "导出错误",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * 打开文件夹
     *
     * @param folder 要打开的文件夹
     */
    private static void openFolder(File folder) {
        try {
            if (folder.exists() && folder.isDirectory()) {
                // 使用Java Desktop API打开文件夹
                Class<?> desktopClass = Class.forName("java.awt.Desktop");
                Object desktop = desktopClass.getMethod("getDesktop").invoke(null);
                desktopClass.getMethod("open", File.class).invoke(desktop, folder);
            }
        } catch (Exception e) {
            // 如果Desktop API不可用，尝试使用系统命令
            try {
                if (System.getProperty("os.name").toLowerCase().contains("win")) {
                    Runtime.getRuntime().exec("explorer.exe \"" + folder.getAbsolutePath() + "\"");
                }
            } catch (IOException ex) {
                // 忽略打开文件夹失败的情况
            }
        }
    }

    /**
     * 导出JTable数据到Excel文件
     *
     * @param table     JTable表格
     * @param sheetName 工作表名称
     */
    public static void exportToExcel(JTable table, String sheetName) {
        exportToExcel(table.getModel(), sheetName);
    }
}