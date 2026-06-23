package com.office.shopping.controller;

import com.office.shopping.model.Product;
import com.office.shopping.dao.ProductDAO;
import com.office.shopping.dao.UserDAO;
import com.office.shopping.model.User;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * 商品详情对话框（管理员版）
 * 与普通用户版不同，包含管理员操作功能
 */
public class AdminProductDetailDialog extends JDialog {

    private Product product;
    private ProductDAO productDAO = new ProductDAO();
    private MainController controller;

    public AdminProductDetailDialog(JFrame parent, Product product, MainController controller) {
        super(parent, "商品详情", true);
        this.product = product;
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setSize(650, 550);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 上方：信息和图片区域
        JPanel topPanel = new JPanel(new BorderLayout(25, 0));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        topPanel.setBackground(Color.WHITE);

        // 左侧：商品图片
        JPanel imagePanel = new JPanel();
        imagePanel.setBackground(new Color(245, 245, 245));
        imagePanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        imagePanel.setPreferredSize(new Dimension(180, 180));
        
        // 尝试加载商品图片
        if (product.getImage() != null && !product.getImage().isEmpty()) {
            String imagePath = product.getImage();
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(imagePath);
                // 缩放图片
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

        // 右侧：商品信息
        JPanel infoPanel = new JPanel(new GridLayout(5, 2, 10, 12));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setPreferredSize(new Dimension(380, 180));

        infoPanel.add(new JLabel("商品名称：", JLabel.RIGHT));
        infoPanel.add(new JLabel(product.getName(), JLabel.LEFT));

        infoPanel.add(new JLabel("商品ID：", JLabel.RIGHT));
        infoPanel.add(new JLabel(String.valueOf(product.getId()), JLabel.LEFT));

        infoPanel.add(new JLabel("所属店铺：", JLabel.RIGHT));
        String shopName = getShopName(product.getSellerId());
        infoPanel.add(new JLabel(shopName, JLabel.LEFT));

        infoPanel.add(new JLabel("分类：", JLabel.RIGHT));
        infoPanel.add(new JLabel(product.getCategory(), JLabel.LEFT));

        infoPanel.add(new JLabel("价格：", JLabel.RIGHT));
        JLabel priceLabel = new JLabel("¥" + String.format("%.2f", product.getPrice()));
        priceLabel.setForeground(new Color(192, 57, 43));
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        infoPanel.add(priceLabel);

        topPanel.add(infoPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 中间：库存和描述
        JPanel midPanel = new JPanel(new BorderLayout());
        midPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        midPanel.setBackground(Color.WHITE);

        // 库存信息
        JPanel stockPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        stockPanel.setBackground(Color.WHITE);
        JLabel stockLabel = new JLabel("库存：" + product.getStock());
        if (product.getStock() < 10) {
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
        descArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        descArea.setPreferredSize(new Dimension(0, 80));
        midPanel.add(new JScrollPane(descArea), BorderLayout.SOUTH);
        add(midPanel, BorderLayout.CENTER);

        // 下方：操作按钮区域
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        actionPanel.setBackground(Color.WHITE);

        JButton editBtn = new JButton("编辑商品");
        editBtn.setBackground(new Color(52, 152, 219));
        editBtn.setForeground(Color.WHITE);
        editBtn.setBorderPainted(false);
        editBtn.setPreferredSize(new Dimension(100, 35));
        editBtn.addActionListener(e -> editProduct());

        JButton disableBtn = new JButton(product.getStatus().equals("active") ? "下架商品" : "上架商品");
        disableBtn.setBackground(new Color(230, 126, 34));
        disableBtn.setForeground(Color.WHITE);
        disableBtn.setBorderPainted(false);
        disableBtn.setPreferredSize(new Dimension(100, 35));
        disableBtn.addActionListener(e -> changeStatus(product.getStatus().equals("active") ? "inactive" : "active"));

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
        actionPanel.add(disableBtn);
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

    private String getShopName(int sellerId) {
        try {
            UserDAO userDAO = new UserDAO();
            User seller = userDAO.getUserById(sellerId);
            return seller != null ? seller.getUsername() : "未知店铺";
        } catch (Exception e) {
            return "未知店铺";
        }
    }

    private void editProduct() {
        JOptionPane.showMessageDialog(this, "编辑功能开发中...", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void changeStatus(String newStatus) {
        productDAO.updateProductStatus(product.getId(), newStatus);
        String statusText = newStatus.equals("active") ? "上架" : "下架";
        JOptionPane.showMessageDialog(this, "商品已" + statusText + "！", "操作成功", JOptionPane.INFORMATION_MESSAGE);
        if (controller != null) {
            controller.refreshProductManagePanel();
        }
        dispose();
    }

    private void deleteProduct() {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除该商品吗？此操作不可撤销！", "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            productDAO.deleteProduct(product.getId());
            JOptionPane.showMessageDialog(this, "商品删除成功！", "操作成功", JOptionPane.INFORMATION_MESSAGE);
            if (controller != null) {
                controller.refreshProductManagePanel();
            }
            dispose();
        }
    }
}