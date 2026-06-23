package com.office.shopping.controller;

import com.office.shopping.model.Product;
import com.office.shopping.model.User;
import com.office.shopping.service.FavoriteService;
import com.office.shopping.service.FriendService;
import com.office.shopping.service.ProductService;
import com.office.shopping.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;

/**
 * 店铺详情对话框
 * <p>
 * 显示店铺信息，支持收藏店铺、查看评价、浏览店铺商品
 * </p>
 *
 * @author 系统开发团队
 * @version 1.0
 */
public class ShopDetailDialog extends JDialog {

    private User currentUser;
    private User seller;
    private ProductService productService = new ProductService();
    private FavoriteService favoriteService = new FavoriteService();
    private UserService userService = new UserService();
    private FriendService friendService = new FriendService();
    private JButton favoriteButton;

    public ShopDetailDialog(JFrame parent, User currentUser, int sellerId) {
        super(parent, "店铺详情", true);
        this.currentUser = currentUser;
        this.seller = userService.getUserById(sellerId);
        initUI();
    }

    private void initUI() {
        setSize(900, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        // 顶部店铺信息面板
        JPanel topPanel = createShopInfoPanel();
        add(topPanel, BorderLayout.NORTH);

        // 中间商品列表面板
        JPanel centerPanel = createProductListPanel();
        add(centerPanel, BorderLayout.CENTER);
    }

    /**
     * 创建店铺信息面板
     */
    private JPanel createShopInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // 左侧：店铺头像和名称
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);

        // 店铺头像
        JLabel avatarLabel = new JLabel();
        avatarLabel.setPreferredSize(new Dimension(100, 100));
        avatarLabel.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        avatarLabel.setHorizontalAlignment(JLabel.CENTER);
        avatarLabel.setVerticalAlignment(JLabel.CENTER);

        // 尝试加载卖家头像
        String avatarPath = "img/userimg/" + seller.getId() + ".png";
        File avatarFile = new File(avatarPath);
        if (avatarFile.exists()) {
            ImageIcon avatarIcon = new ImageIcon(avatarPath);
            Image scaledAvatar = avatarIcon.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(scaledAvatar));
        } else {
            avatarLabel.setText("店铺");
            avatarLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            avatarLabel.setForeground(Color.GRAY);
        }
        leftPanel.add(avatarLabel, BorderLayout.WEST);

        // 店铺信息
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 0, 0));

        JLabel nameLabel = new JLabel(seller.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        nameLabel.setForeground(Color.BLACK);
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(8));

        JLabel roleLabel = new JLabel("店铺");
        roleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        roleLabel.setForeground(Color.GRAY);
        infoPanel.add(roleLabel);
        infoPanel.add(Box.createVerticalStrut(8));

        // 用户ID和状态
        JPanel idStatusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        idStatusPanel.setBackground(Color.WHITE);

        JLabel idLabel = new JLabel("用户ID: " + seller.getId());
        idLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        idLabel.setForeground(Color.GRAY);
        idStatusPanel.add(idLabel);

        // 状态标签
        JLabel statusLabel = createStatusLabel(seller.getStatus());
        idStatusPanel.add(statusLabel);

        infoPanel.add(idStatusPanel);
        infoPanel.add(Box.createVerticalStrut(8));

        // 联系方式
        StringBuilder contactInfo = new StringBuilder();
        if (seller.getPhone() != null && !seller.getPhone().isEmpty()) {
            contactInfo.append("电话: ").append(seller.getPhone());
        }
        if (seller.getEmail() != null && !seller.getEmail().isEmpty()) {
            if (contactInfo.length() > 0)
                contactInfo.append(" | ");
            contactInfo.append("邮箱: ").append(seller.getEmail());
        }
        JLabel contactLabel = new JLabel(contactInfo.toString());
        contactLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        contactLabel.setForeground(Color.GRAY);
        infoPanel.add(contactLabel);

        leftPanel.add(infoPanel, BorderLayout.CENTER);
        panel.add(leftPanel, BorderLayout.WEST);

        // 右侧：操作按钮
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setBackground(Color.WHITE);

        // 联系商家按钮
        JButton contactBtn = new JButton("联系商家");
        contactBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contactBtn.setBackground(new Color(46, 204, 113));
        contactBtn.setForeground(Color.WHITE);
        contactBtn.setBorder(null);
        contactBtn.setPreferredSize(new Dimension(100, 35));
        contactBtn.addActionListener(e -> addFriendAndContact());
        rightPanel.add(contactBtn);

        // 评价按钮
        JButton reviewBtn = new JButton("店铺评价");
        reviewBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        reviewBtn.setBackground(new Color(52, 152, 219));
        reviewBtn.setForeground(Color.WHITE);
        reviewBtn.setBorder(null);
        reviewBtn.setPreferredSize(new Dimension(100, 35));
        reviewBtn.addActionListener(e -> showReviewDialog());
        rightPanel.add(reviewBtn);

        // 收藏按钮
        favoriteButton = new JButton();
        updateFavoriteButton();
        favoriteButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        favoriteButton.setBorder(null);
        favoriteButton.setPreferredSize(new Dimension(100, 35));
        favoriteButton.addActionListener(e -> toggleFavorite());
        rightPanel.add(favoriteButton);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    /**
     * 创建商品列表面板
     */
    private JPanel createProductListPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));

        // 标题栏
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel titleLabel = new JLabel("店铺商品");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titlePanel.add(titleLabel, BorderLayout.WEST);

        JButton viewAllBtn = new JButton("查看全部商品");
        viewAllBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        viewAllBtn.setBackground(new Color(52, 152, 219));
        viewAllBtn.setForeground(Color.WHITE);
        viewAllBtn.setBorder(null);
        viewAllBtn.setPreferredSize(new Dimension(120, 28));
        viewAllBtn.addActionListener(e -> showAllProducts());
        titlePanel.add(viewAllBtn, BorderLayout.EAST);

        panel.add(titlePanel, BorderLayout.NORTH);

        // 商品列表
        List<Product> products = productService.getProductsBySellerId(seller.getId());

        JPanel productPanel = new JPanel();
        if (products.isEmpty()) {
            JLabel emptyLabel = new JLabel("该店铺暂无商品");
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
            productPanel.add(emptyLabel);
        } else {
            // 显示前6个商品
            int displayCount = Math.min(6, products.size());
            productPanel.setLayout(new GridLayout(2, 3, 15, 15));
            productPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));
            productPanel.setBackground(new Color(245, 245, 245));

            for (int i = 0; i < displayCount; i++) {
                Product product = products.get(i);
                productPanel.add(createProductCard(product));
            }
        }

        JScrollPane scrollPane = new JScrollPane(productPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建商品卡片
     */
    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        card.setPreferredSize(new Dimension(250, 200));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 商品图片
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new BorderLayout());
        imagePanel.setPreferredSize(new Dimension(250, 140));

        ImageIcon icon = null;
        String imagePath = "img/goods/" + product.getSellerId() + "/" +
                (product.getCategory() != null ? product.getCategory() : "default") + "/" + product.getId() + ".png";
        File imageFile = new File(imagePath);

        if (!imageFile.exists()) {
            imagePath = "img/userimg/haven't_photo.png";
        }

        icon = new ImageIcon(imagePath);
        Image scaledImage = icon.getImage().getScaledInstance(240, 130, Image.SCALE_SMOOTH);
        JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imagePanel.add(imageLabel, BorderLayout.CENTER);
        card.add(imagePanel, BorderLayout.NORTH);

        // 商品信息
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BorderLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JLabel nameLabel = new JLabel(product.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        nameLabel.setForeground(Color.BLACK);
        nameLabel.setHorizontalAlignment(JLabel.LEFT);
        infoPanel.add(nameLabel, BorderLayout.WEST);

        JLabel priceLabel = new JLabel("¥" + product.getPrice());
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        priceLabel.setForeground(Color.RED);
        infoPanel.add(priceLabel, BorderLayout.EAST);

        card.add(infoPanel, BorderLayout.SOUTH);

        // 点击事件
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ProductDetailDialog dialog = new ProductDetailDialog(
                        (JFrame) SwingUtilities.getWindowAncestor(ShopDetailDialog.this),
                        product, currentUser);
                dialog.setVisible(true);
            }
        });

        return card;
    }

    /**
     * 更新收藏按钮状态
     */
    private void updateFavoriteButton() {
        boolean isFavorited = favoriteService.isShopFavorited(currentUser.getId(), seller.getId());
        if (isFavorited) {
            favoriteButton.setText("已收藏");
            favoriteButton.setBackground(new Color(240, 150, 50));
            favoriteButton.setForeground(Color.WHITE);
        } else {
            favoriteButton.setText("收藏店铺");
            favoriteButton.setBackground(new Color(245, 245, 245));
            favoriteButton.setForeground(Color.BLACK);
            favoriteButton.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        }
    }

    /**
     * 切换收藏状态
     */
    private void toggleFavorite() {
        boolean result = favoriteService.toggleShopFavorite(currentUser.getId(), seller.getId());
        updateFavoriteButton();

        if (result) {
            JOptionPane.showMessageDialog(this, "收藏成功", "提示", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "已取消收藏", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * 添加商家为好友
     */
    private void addFriendAndContact() {
        int userId = currentUser.getId();
        int sellerId = seller.getId();

        try {
            // 检查是否已经是好友
            if (friendService.isFriend(userId, sellerId)) {
                JOptionPane.showMessageDialog(this, "您已添加该商家为好友，可在消息面板发送信息",
                        "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // 双向建立好友关系
            friendService.addFriend(userId, sellerId);
            friendService.addFriend(sellerId, userId);

            // 设置双方关系为已接受
            friendService.acceptFriend(userId, sellerId);
            friendService.acceptFriend(sellerId, userId);

            JOptionPane.showMessageDialog(this, "已添加商家为好友，可在消息面板发送信息",
                    "提示", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "添加好友失败: " + e.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 显示评价对话框
     */
    private void showReviewDialog() {
        JOptionPane.showMessageDialog(this, "店铺评价功能开发中...", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 显示全部商品
     */
    private void showAllProducts() {
        JOptionPane.showMessageDialog(this, "查看全部商品功能开发中...\n店铺: " + seller.getName(), "提示",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 创建状态标签
     */
    private JLabel createStatusLabel(String status) {
        JLabel label = new JLabel();
        label.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        label.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        switch (status) {
            case "unverified":
                label.setText("未审核");
                label.setBackground(new Color(243, 156, 18)); // 橙色
                label.setForeground(Color.WHITE);
                break;
            case "reviewing":
                label.setText("审核中");
                label.setBackground(new Color(52, 152, 219)); // 蓝色
                label.setForeground(Color.WHITE);
                break;
            case "abnormal":
                label.setText("有异常");
                label.setBackground(new Color(231, 76, 60)); // 红色
                label.setForeground(Color.WHITE);
                break;
            case "normal":
                label.setText("正常");
                label.setBackground(new Color(46, 204, 113)); // 绿色
                label.setForeground(Color.WHITE);
                break;
            default:
                label.setText("未知");
                label.setBackground(Color.GRAY);
                label.setForeground(Color.WHITE);
        }

        label.setOpaque(true);
        return label;
    }
}