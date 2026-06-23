package com.office.shopping.controller;

import com.office.shopping.model.PointProduct;
import com.office.shopping.dao.PointProductDAO;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class AddPointProductDialog extends JDialog {

    private PointProductManagePanel managePanel;
    private PointProductDAO productDAO = new PointProductDAO();
    private PointProduct editingProduct;

    private JTextField nameField;
    private JTextArea descArea;
    private JTextField pointsField;
    private JTextField stockField;
    private JTextField tagsField;
    private JComboBox<String> categoryBox;
    private JLabel imageLabel;
    private String imagePath;

    public AddPointProductDialog(JFrame parent, PointProductManagePanel managePanel) {
        super(parent, "添加积分商品", true);
        this.managePanel = managePanel;
        initUI();
    }

    public AddPointProductDialog(JFrame parent, PointProductManagePanel managePanel, PointProduct product) {
        super(parent, "编辑积分商品", true);
        this.managePanel = managePanel;
        this.editingProduct = product;
        initUI();
        loadProductData();
    }

    private void initUI() {
        setSize(500, 550);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // 商品名称
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JLabel("商品名称："), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        nameField = new JTextField(30);
        mainPanel.add(nameField, gbc);
        gbc.gridwidth = 1;

        // 所需积分
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("所需积分："), gbc);

        gbc.gridx = 1;
        pointsField = new JTextField(10);
        mainPanel.add(pointsField, gbc);

        // 库存
        gbc.gridx = 2;
        mainPanel.add(new JLabel("库存："), gbc);

        gbc.gridx = 3;
        stockField = new JTextField(10);
        mainPanel.add(stockField, gbc);

        // 分类
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("分类："), gbc);

        gbc.gridx = 1;
        String[] categories = { "办公用品", "数码产品", "家居用品", "服装配饰", "食品饮料", "美妆护肤", "其他" };
        categoryBox = new JComboBox<>(categories);
        mainPanel.add(categoryBox, gbc);

        // 标签
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("标签："), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        tagsField = new JTextField(30);
        mainPanel.add(tagsField, gbc);
        gbc.gridwidth = 1;

        // 商品描述
        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(new JLabel("商品描述："), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        descArea = new JTextArea(5, 30);
        descArea.setLineWrap(true);
        descArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPanel.add(new JScrollPane(descArea), gbc);
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridwidth = 1;

        // 商品图片
        gbc.gridx = 0;
        gbc.gridy = 5;
        mainPanel.add(new JLabel("商品图片："), gbc);

        gbc.gridx = 1;
        imageLabel = new JLabel("点击选择图片");
        imageLabel.setPreferredSize(new Dimension(150, 120));
        imageLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        imageLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectImage();
            }
        });
        mainPanel.add(imageLabel, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // 底部按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(Color.WHITE);

        JButton saveBtn = new JButton(editingProduct != null ? "保存修改" : "添加商品");
        saveBtn.setBackground(new Color(39, 174, 96));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setBorderPainted(false);
        saveBtn.setPreferredSize(new Dimension(100, 35));
        saveBtn.addActionListener(e -> saveProduct());
        buttonPanel.add(saveBtn);

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setBackground(new Color(149, 165, 166));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setPreferredSize(new Dimension(100, 35));
        cancelBtn.addActionListener(e -> dispose());
        buttonPanel.add(cancelBtn);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadProductData() {
        nameField.setText(editingProduct.getName());
        pointsField.setText(String.valueOf(editingProduct.getPoints()));
        stockField.setText(String.valueOf(editingProduct.getStock()));
        // 将英文分类转换为中文显示
        String cnCategory = categoryToChinese(editingProduct.getCategory());
        categoryBox.setSelectedItem(cnCategory);
        tagsField.setText(editingProduct.getTags());
        descArea.setText(editingProduct.getDescription());
        imagePath = editingProduct.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(imagePath);
                Image img = icon.getImage().getScaledInstance(140, 110, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(img));
                imageLabel.setText("");
            }
        }
    }

    private void selectImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "图片文件", "jpg", "jpeg", "png", "gif", "bmp"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            imagePath = selectedFile.getAbsolutePath();

            ImageIcon icon = new ImageIcon(imagePath);
            Image img = icon.getImage().getScaledInstance(140, 110, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(img));
            imageLabel.setText("");
        }
    }

    private void saveProduct() {
        String name = nameField.getText().trim();
        String pointsStr = pointsField.getText().trim();
        String stockStr = stockField.getText().trim();
        String cnCategory = (String) categoryBox.getSelectedItem();
        String tags = tagsField.getText().trim();
        String description = descArea.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入商品名称！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int points;
        int stock;
        try {
            points = Integer.parseInt(pointsStr);
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "积分和库存必须是数字！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 将中文分类转换为英文存储
        String enCategory = categoryToEnglish(cnCategory);

        PointProduct product = new PointProduct();
        product.setName(name);
        product.setPoints(points);
        product.setStock(stock);
        product.setCategory(enCategory);
        product.setTags(tags);
        product.setDescription(description);
        product.setImagePath(imagePath);
        product.setSellerId(1); // 默认管理员添加

        boolean success;
        if (editingProduct != null) {
            product.setId(editingProduct.getId());
            product.setStatus(editingProduct.getStatus());
            success = productDAO.updateProduct(product);
        } else {
            success = productDAO.addProduct(product);
        }

        if (success) {
            JOptionPane.showMessageDialog(this, editingProduct != null ? "修改成功！" : "添加成功！",
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            managePanel.refresh();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, editingProduct != null ? "修改失败！" : "添加失败！",
                    "错误", JOptionPane.ERROR_MESSAGE);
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
}
