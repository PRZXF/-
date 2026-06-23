package com.office.shopping.controller;

import com.office.shopping.model.PointProduct;
import com.office.shopping.dao.PointProductDAO;
import com.office.shopping.dao.UserDAO;
import com.office.shopping.model.User;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class PointProductDetailDialog extends JDialog {

    private PointProduct product;
    private PointProductDAO productDAO = new PointProductDAO();
    private PointProductManagePanel managePanel;

    public PointProductDetailDialog(JFrame parent, PointProduct product, PointProductManagePanel managePanel) {
        super(parent, "积分商品详情", true);
        this.product = product;
        this.managePanel = managePanel;
        initUI();
    }

    private void initUI() {
        setSize(600, 500);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 顶部信息区域
        JPanel topPanel = new JPanel(new BorderLayout(20, 0));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        topPanel.setBackground(Color.WHITE);

        // 图片区域
        JPanel imagePanel = new JPanel();
        imagePanel.setBackground(new Color(245, 245, 245));
        imagePanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        imagePanel.setPreferredSize(new Dimension(180, 180));

        if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
            File imgFile = new File(product.getImagePath());
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(product.getImagePath());
                Image img = icon.getImage().getScaledInstance(170, 170, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(img));
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                imageLabel.setVerticalAlignment(SwingConstants.CENTER);
                imagePanel.add(imageLabel);
            } else {
                addDefaultImage(imagePanel, "商品图");
            }
        } else {
            addDefaultImage(imagePanel, "商品图");
        }
        topPanel.add(imagePanel, BorderLayout.WEST);

        // 信息区域
        JPanel infoPanel = new JPanel(new GridLayout(5, 2, 10, 12));
        infoPanel.setBackground(Color.WHITE);

        infoPanel.add(new JLabel("商品名称：", JLabel.RIGHT));
        infoPanel.add(new JLabel(product.getName(), JLabel.LEFT));

        infoPanel.add(new JLabel("商品ID：", JLabel.RIGHT));
        infoPanel.add(new JLabel(String.valueOf(product.getId()), JLabel.LEFT));

        infoPanel.add(new JLabel("所需积分：", JLabel.RIGHT));
        JLabel pointsLabel = new JLabel(product.getPoints() + " 积分");
        pointsLabel.setForeground(new Color(241, 196, 15));
        pointsLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        infoPanel.add(pointsLabel);

        infoPanel.add(new JLabel("分类：", JLabel.RIGHT));
        infoPanel.add(new JLabel(product.getCategory(), JLabel.LEFT));

        infoPanel.add(new JLabel("状态：", JLabel.RIGHT));
        String statusText = "on_shelf".equals(product.getStatus()) ? "上架" : "下架";
        JLabel statusLabel = new JLabel(statusText);
        statusLabel.setForeground("on_shelf".equals(product.getStatus()) ? new Color(39, 174, 96) : new Color(192, 57, 43));
        infoPanel.add(statusLabel);

        topPanel.add(infoPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 中间描述区域
        JPanel midPanel = new JPanel(new BorderLayout());
        midPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        midPanel.setBackground(Color.WHITE);

        // 库存信息
        JPanel stockPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        stockPanel.setBackground(Color.WHITE);
        JLabel stockLabel = new JLabel("库存：" + product.getStock());
        if (product.getStock() < 50) {
            stockLabel.setForeground(new Color(230, 126, 34));
        } else {
            stockLabel.setForeground(new Color(39, 174, 96));
        }
        stockPanel.add(stockLabel);
        midPanel.add(stockPanel, BorderLayout.NORTH);

        // 商品描述
        midPanel.add(new JLabel("商品描述："), BorderLayout.CENTER);
        JTextArea descArea = new JTextArea(product.getDescription() != null ? product.getDescription() : "暂无描述");
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBackground(Color.WHITE);
        descArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        descArea.setPreferredSize(new Dimension(0, 80));
        midPanel.add(new JScrollPane(descArea), BorderLayout.SOUTH);
        add(midPanel, BorderLayout.CENTER);

        // 底部操作按钮
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        actionPanel.setBackground(Color.WHITE);

        JButton editBtn = new JButton("编辑商品");
        editBtn.setBackground(new Color(52, 152, 219));
        editBtn.setForeground(Color.WHITE);
        editBtn.setBorderPainted(false);
        editBtn.setPreferredSize(new Dimension(100, 35));
        editBtn.addActionListener(e -> editProduct());

        JButton statusBtn = new JButton("on_shelf".equals(product.getStatus()) ? "下架商品" : "上架商品");
        statusBtn.setBackground("on_shelf".equals(product.getStatus()) ? new Color(230, 126, 34) : new Color(39, 174, 96));
        statusBtn.setForeground(Color.WHITE);
        statusBtn.setBorderPainted(false);
        statusBtn.setPreferredSize(new Dimension(100, 35));
        statusBtn.addActionListener(e -> changeStatus("on_shelf".equals(product.getStatus()) ? "off_shelf" : "on_shelf"));

        JButton deleteBtn = new JButton("删除商品");
        deleteBtn.setBackground(new Color(192, 57, 43));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setBorderPainted(false);
        deleteBtn.setPreferredSize(new Dimension(100, 35));
        deleteBtn.addActionListener(e -> deleteProduct());

        JButton closeBtn = new JButton("关闭");
        closeBtn.setBackground(new Color(149, 165, 166));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBorderPainted(false);
        closeBtn.setPreferredSize(new Dimension(100, 35));
        closeBtn.addActionListener(e -> dispose());

        actionPanel.add(editBtn);
        actionPanel.add(statusBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(closeBtn);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private void addDefaultImage(JPanel panel, String text) {
        JLabel imageLabel = new JLabel(text);
        imageLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        imageLabel.setForeground(new Color(150, 150, 150));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        panel.add(imageLabel);
    }

    private void editProduct() {
        AddPointProductDialog dialog = new AddPointProductDialog((JFrame) getParent(), managePanel, product);
        dispose();
        dialog.setVisible(true);
    }

    private void changeStatus(String newStatus) {
        if (productDAO.updateStatus(product.getId(), newStatus)) {
            String statusText = "on_shelf".equals(newStatus) ? "上架" : "下架";
            JOptionPane.showMessageDialog(this, "商品已" + statusText + "！", "操作成功", JOptionPane.INFORMATION_MESSAGE);
            managePanel.refresh();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "操作失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除该商品吗？此操作不可撤销！", "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (productDAO.deleteProduct(product.getId())) {
                JOptionPane.showMessageDialog(this, "商品删除成功！", "操作成功", JOptionPane.INFORMATION_MESSAGE);
                managePanel.refresh();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
