package com.office.shopping.controller;

import com.office.shopping.model.Product;
import com.office.shopping.model.User;
import com.office.shopping.service.FavoriteService;
import com.office.shopping.service.ProductService;
import com.office.shopping.util.ButtonStyle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;

/**
 * 我的收藏对话框
 * <p>
 * 显示用户已收藏的商品列表
 * </p>
 *
 * @author 系统开发团队
 * @version 1.0
 */
public class MyFavoritesDialog extends JDialog {

    private User currentUser;
    private FavoriteService favoriteService = new FavoriteService();
    private ProductService productService = new ProductService();
    private JPanel favoritesPanel;

    public MyFavoritesDialog(JFrame parent, User user) {
        super(parent, "我的收藏", true);
        this.currentUser = user;
        initUI();
    }

    private void initUI() {
        setSize(800, 500);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 顶部标题
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("我的收藏");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);

        // 中间收藏商品展示区域
        favoritesPanel = new JPanel();
        favoritesPanel.setLayout(new BoxLayout(favoritesPanel, BoxLayout.Y_AXIS));
        favoritesPanel.setBackground(new Color(245, 245, 245));
        favoritesPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JScrollPane scrollPane = new JScrollPane(favoritesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // 底部关闭按钮
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        JButton closeBtn = new JButton("关闭");
        closeBtn.setPreferredSize(new Dimension(100, 32));
        ButtonStyle.setDefaultStyle(closeBtn);
        closeBtn.addActionListener(e -> dispose());
        bottomPanel.add(closeBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        // 加载收藏数据
        loadFavorites();
    }

    private void loadFavorites() {
        favoritesPanel.removeAll();

        List<Product> favoriteProducts = favoriteService.getUserFavoriteProducts(currentUser.getId());

        if (favoriteProducts.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无收藏商品");
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            emptyLabel.setForeground(new Color(108, 117, 125));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            emptyLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
            favoritesPanel.add(Box.createVerticalGlue());
            favoritesPanel.add(emptyLabel);
            favoritesPanel.add(Box.createVerticalGlue());
        } else {
            for (Product product : favoriteProducts) {
                favoritesPanel.add(createFavoriteItem(product));
                favoritesPanel.add(Box.createVerticalStrut(10));
            }
        }

        favoritesPanel.revalidate();
        favoritesPanel.repaint();
    }

    /**
     * 创建收藏商品项
     */
    private JPanel createFavoriteItem(Product product) {
        JPanel item = new JPanel();
        item.setLayout(new BorderLayout(15, 0));
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        item.setPreferredSize(new Dimension(0, 100));

        // 左侧图片区域
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new BorderLayout());
        imagePanel.setBackground(new Color(248, 249, 250));
        imagePanel.setPreferredSize(new Dimension(80, 80));

        ImageIcon icon = loadProductImage(product);
        JLabel imageLabel = new JLabel(icon);
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        item.add(imagePanel, BorderLayout.WEST);

        // 中间商品信息
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        // 商品名称
        JLabel nameLabel = new JLabel(product.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nameLabel.setForeground(new Color(33, 37, 41));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(6));

        // 价格
        JLabel priceLabel = new JLabel("¥" + product.getPrice());
        priceLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        priceLabel.setForeground(new Color(220, 53, 69));
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(priceLabel);
        infoPanel.add(Box.createVerticalStrut(6));

        // 库存
        JLabel stockLabel = new JLabel("库存: " + product.getStock());
        stockLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        stockLabel.setForeground(new Color(108, 117, 125));
        stockLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(stockLabel);

        item.add(infoPanel, BorderLayout.CENTER);

        // 右侧操作按钮
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        // 查看详情按钮
        JButton detailBtn = new JButton("查看详情");
        detailBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        detailBtn.setPreferredSize(new Dimension(80, 28));
        detailBtn.setMaximumSize(new Dimension(80, 28));
        ButtonStyle.setPrimaryStyle(detailBtn);
        detailBtn.addActionListener(e -> showProductDetail(product));
        btnPanel.add(detailBtn);
        btnPanel.add(Box.createVerticalStrut(8));

        // 取消收藏按钮
        JButton removeBtn = new JButton("取消收藏");
        removeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        removeBtn.setPreferredSize(new Dimension(80, 28));
        removeBtn.setMaximumSize(new Dimension(80, 28));
        ButtonStyle.setDangerStyle(removeBtn);
        removeBtn.addActionListener(e -> removeFavorite(product));
        btnPanel.add(removeBtn);

        item.add(btnPanel, BorderLayout.EAST);

        return item;
    }

    /**
     * 加载商品图片
     */
    private ImageIcon loadProductImage(Product product) {
        String imagePath = "img/goods/" + product.getSellerId() + "/" + product.getCategory() + "/" + product.getId() + ".png";
        File imageFile = new File(imagePath);

        if (!imageFile.exists()) {
            // 尝试从描述字段获取
            String desc = product.getDescription();
            if (desc != null && !desc.isEmpty()) {
                String descPath = "img/goods/" + desc + ".png";
                if (new File(descPath).exists()) {
                    imagePath = descPath;
                }
            }
        }

        if (new File(imagePath).exists()) {
            ImageIcon icon = new ImageIcon(imagePath);
            Image scaled = icon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        }

        // 返回默认图片
        ImageIcon icon = new ImageIcon("img/userimg/haven't_photo.png");
        Image scaled = icon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    /**
     * 显示商品详情
     */
    private void showProductDetail(Product product) {
        JFrame parentFrame = (JFrame) getOwner();
        ProductDetailDialog detailDialog = new ProductDetailDialog(parentFrame, product, currentUser);
        // 刷新列表
        loadFavorites();
    }

    /**
     * 取消收藏
     */
    private void removeFavorite(Product product) {
        int confirm = JOptionPane.showConfirmDialog(this, "确定取消收藏该商品？", "确认取消", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = favoriteService.removeFavorite(currentUser.getId(), product.getId());
            if (success) {
                JOptionPane.showMessageDialog(this, "已取消收藏");
                loadFavorites();
            } else {
                JOptionPane.showMessageDialog(this, "取消收藏失败");
            }
        }
    }
}
