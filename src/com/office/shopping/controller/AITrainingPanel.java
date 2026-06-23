package com.office.shopping.controller;

import com.office.shopping.dao.AITrainingDataDAO;
import com.office.shopping.dao.UserDAO;
import com.office.shopping.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.Vector;

/**
 * AI训练数据管理面板
 * 管理员审核和管理用户提交的AI训练数据
 */
public class AITrainingPanel extends JPanel {

    private MainController mainController;
    private AITrainingDataDAO trainingDataDAO;
    private UserDAO userDAO;

    // 组件
    private JComboBox<String> filterComboBox; // 筛选下拉框
    private JTextField searchField; // 搜索输入框
    private JButton searchButton; // 搜索按钮
    private JTable dataTable; // 数据表格
    private DefaultTableModel tableModel; // 表格模型
    private JLabel totalLabel; // 统计标签

    // 筛选选项
    private static final String FILTER_ALL = "全部";
    private static final String FILTER_TRAINED = "已训练";
    private static final String FILTER_UNTRAINED = "未训练";

    /**
     * 构造函数
     */
    public AITrainingPanel(MainController mainController) {
        this.mainController = mainController;
        this.trainingDataDAO = new AITrainingDataDAO();
        this.userDAO = new UserDAO();

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        initializeComponents();
        loadData();
    }

    /**
     * 初始化组件
     */
    private void initializeComponents() {
        // 标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(139, 92, 246)); // 紫色主题
        titlePanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("AI训练数据管理");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel, BorderLayout.WEST);

        JLabel subtitleLabel = new JLabel("审核用户提交的纠正数据，用于AI模型训练");
        subtitleLabel.setFont(new Font("宋体", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(200, 220, 255));
        titlePanel.add(subtitleLabel, BorderLayout.EAST);

        add(titlePanel, BorderLayout.NORTH);

        // 筛选面板（上面1/4）
        JPanel filterPanel = new JPanel(new BorderLayout(10, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        filterPanel.setPreferredSize(new Dimension(0, 120));

        // 左侧：筛选和统计
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        leftPanel.setBackground(Color.WHITE);

        // 筛选标签和下拉框
        JLabel filterLabel = new JLabel("筛选状态：");
        filterLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        leftPanel.add(filterLabel);

        filterComboBox = new JComboBox<>(new String[] { FILTER_ALL, FILTER_TRAINED, FILTER_UNTRAINED });
        filterComboBox.setFont(new Font("宋体", Font.PLAIN, 14));
        filterComboBox.setPreferredSize(new Dimension(120, 30));
        filterComboBox.addActionListener(e -> loadData());
        leftPanel.add(filterComboBox);

        // 统计标签
        totalLabel = new JLabel("加载中...");
        totalLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        totalLabel.setForeground(new Color(100, 100, 100));
        leftPanel.add(Box.createHorizontalStrut(20));
        leftPanel.add(totalLabel);

        // 右侧：搜索
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        rightPanel.setBackground(Color.WHITE);

        searchField = new JTextField();
        searchField.setFont(new Font("宋体", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(200, 30));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200)),
                new EmptyBorder(5, 10, 5, 10)));

        searchButton = new JButton("搜索");
        searchButton.setFont(new Font("宋体", Font.PLAIN, 14));
        searchButton.setBackground(new Color(59, 130, 246));
        searchButton.setForeground(Color.WHITE);
        searchButton.setPreferredSize(new Dimension(80, 30));
        searchButton.addActionListener(e -> searchData());

        rightPanel.add(searchField);
        rightPanel.add(searchButton);

        filterPanel.add(leftPanel, BorderLayout.CENTER);
        filterPanel.add(rightPanel, BorderLayout.EAST);

        add(filterPanel, BorderLayout.NORTH);

        // 表格面板（下面3/4）
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        // 创建表格
        String[] columnNames = { "ID", "图片路径", "原始结果", "纠正结果", "提交用户", "提交时间", "状态", "是否已训练", "详情" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 所有单元格不可编辑
            }
        };

        dataTable = new JTable(tableModel);
        dataTable.setFont(new Font("宋体", Font.PLAIN, 13));
        dataTable.setRowHeight(35);
        dataTable.getTableHeader().setFont(new Font("宋体", Font.BOLD, 14));
        dataTable.getTableHeader().setBackground(new Color(245, 245, 245));
        dataTable.getTableHeader().setForeground(new Color(50, 50, 50));

        // 设置列宽
        dataTable.getColumnModel().getColumn(0).setPreferredWidth(50); // ID
        dataTable.getColumnModel().getColumn(1).setPreferredWidth(200); // 图片路径
        dataTable.getColumnModel().getColumn(2).setPreferredWidth(100); // 原始结果
        dataTable.getColumnModel().getColumn(3).setPreferredWidth(100); // 纠正结果
        dataTable.getColumnModel().getColumn(4).setPreferredWidth(80); // 提交用户
        dataTable.getColumnModel().getColumn(5).setPreferredWidth(140); // 提交时间
        dataTable.getColumnModel().getColumn(6).setPreferredWidth(80); // 状态
        dataTable.getColumnModel().getColumn(7).setPreferredWidth(80); // 是否已训练
        dataTable.getColumnModel().getColumn(8).setPreferredWidth(80); // 详情

        // 添加详情按钮
        dataTable.getColumn("详情").setCellRenderer(new ButtonRenderer());
        dataTable.getColumn("详情").setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(dataTable);
        scrollPane.setBorder(new LineBorder(new Color(230, 230, 230)));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
    }

    /**
     * 加载数据
     */
    private void loadData() {
        String filter = getFilterValue();
        List<Map<String, Object>> dataList = trainingDataDAO.getTrainingDataByFilter(filter);
        updateTable(dataList);
        updateStatistics();
    }

    /**
     * 搜索数据
     */
    private void searchData() {
        String keyword = searchField.getText().trim();
        String filter = getFilterValue();

        List<Map<String, Object>> dataList;
        if (keyword.isEmpty()) {
            dataList = trainingDataDAO.getTrainingDataByFilter(filter);
        } else {
            dataList = trainingDataDAO.searchTrainingData(keyword, filter);
        }

        updateTable(dataList);
    }

    /**
     * 更新表格数据
     */
    private void updateTable(List<Map<String, Object>> dataList) {
        tableModel.setRowCount(0);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        for (Map<String, Object> data : dataList) {
            Vector<Object> row = new Vector<>();
            row.add(data.get("id")); // ID
            row.add(data.get("image_path")); // 图片路径
            row.add(data.get("original_result")); // 原始结果
            row.add(data.get("correct_result") != null ? data.get("correct_result") : "-"); // 纠正结果
            row.add(getUserName((Integer) data.get("user_id"))); // 提交用户
            row.add(data.get("submit_time") != null ? dateFormat.format(data.get("submit_time")) : "-"); // 提交时间
            row.add(getStatusText((String) data.get("status"))); // 状态
            row.add((Integer) data.get("is_used_for_training") == 1 ? "已训练" : "未训练"); // 是否已训练
            row.add("详情"); // 详情按钮

            tableModel.addRow(row);
        }
    }

    /**
     * 更新统计信息
     */
    private void updateStatistics() {
        Map<String, Integer> stats = trainingDataDAO.getStatistics();
        totalLabel.setText(String.format("总计：%d 条 | 已训练：%d 条 | 未训练：%d 条 | 待审核：%d 条",
                stats.get("total"),
                stats.get("trained"),
                stats.get("untrained"),
                stats.get("pending")));
    }

    /**
     * 获取筛选值
     */
    private String getFilterValue() {
        String selected = (String) filterComboBox.getSelectedItem();
        if (FILTER_TRAINED.equals(selected)) {
            return "trained";
        } else if (FILTER_UNTRAINED.equals(selected)) {
            return "untrained";
        }
        return "all";
    }

    /**
     * 获取用户名
     */
    private String getUserName(int userId) {
        if (userId == 0) {
            return "系统";
        }
        try {
            User user = userDAO.getUserById(userId);
            if (user != null) {
                return user.getUsername();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "用户" + userId;
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(String status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case "pending":
                return "待审核";
            case "approved":
                return "已通过";
            case "rejected":
                return "已拒绝";
            default:
                return status;
        }
    }

    /**
     * 按钮渲染器
     */
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("宋体", Font.PLAIN, 12));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            // 获取该行的"是否已训练"列的值
            int trainedColumn = 7;
            Object trainedValue = table.getValueAt(row, trainedColumn);
            boolean isTrained = "已训练".equals(trainedValue);

            if (isTrained) {
                setBackground(new Color(150, 150, 150)); // 灰色
                setForeground(Color.WHITE);
            } else {
                setBackground(new Color(59, 130, 246)); // 蓝色
                setForeground(Color.WHITE);
            }

            setText(value != null ? value.toString() : "");
            return this;
        }
    }

    /**
     * 按钮编辑器
     */
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("宋体", Font.PLAIN, 12));
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {

            // 获取该行的"是否已训练"列的值
            int trainedColumn = 7;
            Object trainedValue = table.getValueAt(row, trainedColumn);
            boolean isTrained = "已训练".equals(trainedValue);

            if (isTrained) {
                button.setBackground(new Color(150, 150, 150)); // 灰色
                button.setForeground(Color.WHITE);
            } else {
                button.setBackground(new Color(59, 130, 246)); // 蓝色
                button.setForeground(Color.WHITE);
            }

            label = (value != null) ? value.toString() : "";
            button.setText(label);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                // 获取当前行的数据ID
                int selectedRow = dataTable.getSelectedRow();
                if (selectedRow >= 0) {
                    Object idValue = dataTable.getValueAt(selectedRow, 0);
                    if (idValue != null) {
                        int id = Integer.parseInt(idValue.toString());
                        // 打开详情窗口（先不写）
                        JOptionPane.showMessageDialog(AITrainingPanel.this,
                                "详情功能开发中...\n数据ID: " + id,
                                "提示",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}
