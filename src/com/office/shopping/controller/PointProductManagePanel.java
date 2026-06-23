package com.office.shopping.controller;

import com.office.shopping.model.PointProduct;
import com.office.shopping.dao.PointProductDAO;
import com.office.shopping.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PointProductManagePanel extends JPanel {

    private JTable productTable;
    private DefaultTableModel tableModel;
    private PointProductDAO productDAO = new PointProductDAO();
    private JTextField searchField;
    private JComboBox<String> categoryBox;
    private MainController controller;

    public PointProductManagePanel(MainController controller) {
        this.controller = controller;
        initUI();
        loadProducts();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // 顶部搜索栏
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topPanel.setBackground(Color.WHITE);

        // 添加商品按钮
        JButton addBtn = new JButton("添加积分商品");
        addBtn.setBackground(new Color(39, 174, 96));
        addBtn.setForeground(Color.WHITE);
        addBtn.setBorderPainted(false);
        addBtn.setPreferredSize(new Dimension(120, 35));
        addBtn.addActionListener(e -> showAddProductDialog());
        topPanel.add(addBtn);

        // 搜索框
        searchField = new JTextField(20);
        searchField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        searchField.setPreferredSize(new Dimension(200, 30));
        topPanel.add(new JLabel("搜索："));
        topPanel.add(searchField);

        JButton searchBtn = new JButton("搜索");
        searchBtn.setBackground(new Color(52, 152, 219));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorderPainted(false);
        searchBtn.setPreferredSize(new Dimension(60, 30));
        searchBtn.addActionListener(e -> searchProducts());
        topPanel.add(searchBtn);

        // 分类筛选（中文显示）
        String[] categories = { "全部", "办公用品", "数码产品", "家居用品", "服装配饰", "食品饮料", "美妆护肤", "其他" };
        categoryBox = new JComboBox<>(categories);
        categoryBox.setPreferredSize(new Dimension(120, 30));
        categoryBox.addActionListener(e -> filterByCategory());
        topPanel.add(new JLabel("分类："));
        topPanel.add(categoryBox);

        add(topPanel, BorderLayout.NORTH);

        // 商品列表表格
        String[] columns = { "ID", "商品名称", "所需积分", "库存", "分类", "状态", "操作" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setRowHeight(30);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scrollPane, BorderLayout.CENTER);

        // 添加右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem detailItem = new JMenuItem("查看详情");
        detailItem.addActionListener(e -> showProductDetail());
        popupMenu.add(detailItem);

        JMenuItem editItem = new JMenuItem("编辑");
        editItem.addActionListener(e -> editProduct());
        popupMenu.add(editItem);

        JMenuItem deleteItem = new JMenuItem("删除");
        deleteItem.addActionListener(e -> deleteProduct());
        popupMenu.add(deleteItem);

        productTable.setComponentPopupMenu(popupMenu);

        // 双击查看详情
        productTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showProductDetail();
                }
            }
        });
    }

    public void loadProducts() {
        List<PointProduct> products = productDAO.getAllProducts();
        updateTable(products);
    }

    private void searchProducts() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadProducts();
        } else {
            List<PointProduct> products = productDAO.searchProducts(keyword);
            updateTable(products);
        }
    }

    private void filterByCategory() {
        String category = (String) categoryBox.getSelectedItem();
        if ("全部".equals(category)) {
            loadProducts();
        } else {
            // 将中文分类转换为英文分类用于数据库查询
            String enCategory = categoryToEnglish(category);
            List<PointProduct> products = productDAO.getProductsByCategory(enCategory);
            updateTable(products);
        }
    }

    private void updateTable(List<PointProduct> products) {
        tableModel.setRowCount(0);
        for (PointProduct product : products) {
            String statusText = "on_shelf".equals(product.getStatus()) ? "上架" : "下架";
            String categoryText = categoryToChinese(product.getCategory());
            Object[] row = {
                    product.getId(),
                    product.getName(),
                    product.getPoints() + "积分",
                    product.getStock(),
                    categoryText,
                    statusText,
                    "详情 | 编辑 | 删除"
            };
            tableModel.addRow(row);
        }
    }

    // 中文分类转英文
    private String categoryToEnglish(String cnCategory) {
        switch (cnCategory) {
            case "办公用品":
                return "office_supplies";
            case "数码产品":
                return "digital";
            case "家居用品":
                return "home";
            case "服装配饰":
                return "clothing";
            case "食品饮料":
                return "food";
            case "美妆护肤":
                return "beauty";
            default:
                return "other";
        }
    }

    // 英文分类转中文
    private String categoryToChinese(String enCategory) {
        if (enCategory == null)
            return "其他";
        switch (enCategory) {
            case "office_supplies":
                return "办公用品";
            case "digital":
                return "数码产品";
            case "home":
                return "家居用品";
            case "clothing":
                return "服装配饰";
            case "food":
                return "食品饮料";
            case "beauty":
                return "美妆护肤";
            default:
                return "其他";
        }
    }

    private void showAddProductDialog() {
        AddPointProductDialog dialog = new AddPointProductDialog(controller.getFrame(), this);
        dialog.setVisible(true);
    }

    private void showProductDetail() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            int productId = (int) tableModel.getValueAt(selectedRow, 0);
            PointProduct product = productDAO.getProductById(productId);
            if (product != null) {
                PointProductDetailDialog dialog = new PointProductDetailDialog(controller.getFrame(), product, this);
                dialog.setVisible(true);
            }
        }
    }

    private void editProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            int productId = (int) tableModel.getValueAt(selectedRow, 0);
            PointProduct product = productDAO.getProductById(productId);
            if (product != null) {
                AddPointProductDialog dialog = new AddPointProductDialog(controller.getFrame(), this, product);
                dialog.setVisible(true);
            }
        }
    }

    private void deleteProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            int productId = (int) tableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "确定要删除该积分商品吗？", "确认删除", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (productDAO.deleteProduct(productId)) {
                    JOptionPane.showMessageDialog(this, "删除成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                    loadProducts();
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    public void refresh() {
        loadProducts();
    }
}
