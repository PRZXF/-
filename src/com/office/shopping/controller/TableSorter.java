package com.office.shopping.controller;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 表格排序工具类
 * 支持点击表头进行升序/降序排序
 */
public class TableSorter {

    /**
     * 为表格添加表头点击排序功能
     *
     * @param table 要添加排序功能的表格
     */
    public static void enableSorting(JTable table) {
        // 存储每列的排序状态：null=未排序，true=升序，false=降序
        final Boolean[] sortStates = new Boolean[table.getColumnCount()];
        
        // 添加表头点击监听器
        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int column = table.columnAtPoint(e.getPoint());
                if (column >= 0) {
                    // 切换排序状态
                    if (sortStates[column] == null) {
                        sortStates[column] = true; // 第一次点击：升序
                    } else {
                        sortStates[column] = !sortStates[column]; // 再次点击：切换
                    }
                    
                    // 重置其他列的排序状态
                    for (int i = 0; i < sortStates.length; i++) {
                        if (i != column) {
                            sortStates[i] = null;
                        }
                    }
                    
                    // 执行排序
                    sortTable(table, column, sortStates[column]);
                    
                    // 更新表头显示（添加排序指示器）
                    updateHeaderDisplay(table, column, sortStates[column]);
                }
            }
        });
    }

    /**
     * 对表格进行排序
     *
     * @param table    表格
     * @param column   排序列
     * @param ascending true=升序，false=降序
     */
    private static void sortTable(JTable table, int column, Boolean ascending) {
        if (ascending == null) {
            return; // 不排序
        }

        TableModel model = table.getModel();
        if (!(model instanceof DefaultTableModel)) {
            return;
        }

        DefaultTableModel tableModel = (DefaultTableModel) model;
        
        // 收集所有行数据
        List<Object[]> rows = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Object[] row = new Object[tableModel.getColumnCount()];
            for (int j = 0; j < tableModel.getColumnCount(); j++) {
                row[j] = tableModel.getValueAt(i, j);
            }
            rows.add(row);
        }

        // 执行排序
        final int sortColumn = column;
        final boolean isAscending = ascending;
        
        Collections.sort(rows, new Comparator<Object[]>() {
            @Override
            public int compare(Object[] row1, Object[] row2) {
                Object value1 = row1[sortColumn];
                Object value2 = row2[sortColumn];
                
                int result = compareValues(value1, value2);
                return isAscending ? result : -result;
            }
        });

        // 清空表格并重新添加排序后的数据
        tableModel.setRowCount(0);
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    /**
     * 比较两个值
     */
    private static int compareValues(Object value1, Object value2) {
        if (value1 == null && value2 == null) {
            return 0;
        }
        if (value1 == null) {
            return -1;
        }
        if (value2 == null) {
            return 1;
        }

        // 尝试作为数字比较
        try {
            if (value1 instanceof Number && value2 instanceof Number) {
                double num1 = ((Number) value1).doubleValue();
                double num2 = ((Number) value2).doubleValue();
                return Double.compare(num1, num2);
            }
            
            // 尝试解析为数字
            double num1 = Double.parseDouble(value1.toString().replaceAll("[^0-9.-]", ""));
            double num2 = Double.parseDouble(value2.toString().replaceAll("[^0-9.-]", ""));
            return Double.compare(num1, num2);
        } catch (NumberFormatException e) {
            // 不是数字，按字符串比较
            return value1.toString().compareToIgnoreCase(value2.toString());
        }
    }

    /**
     * 更新表头显示，添加排序指示器
     *
     * @param table    表格
     * @param column   排序列
     * @param ascending true=升序，false=降序
     */
    private static void updateHeaderDisplay(JTable table, int column, Boolean ascending) {
        for (int i = 0; i < table.getColumnCount(); i++) {
            String columnName = table.getColumnName(i);
            
            // 移除旧的排序指示器
            columnName = columnName.replace(" ▲", "").replace(" ▼", "");
            
            // 添加新的排序指示器
            if (i == column && ascending != null) {
                columnName += ascending ? " ▲" : " ▼";
            }
            
            table.getColumnModel().getColumn(i).setHeaderValue(columnName);
        }
        
        table.getTableHeader().repaint();
    }
}