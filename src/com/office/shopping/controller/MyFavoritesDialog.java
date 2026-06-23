package com.office.shopping.controller;

import com.office.shopping.model.Product;
import com.office.shopping.model.User;
import com.office.shopping.service.FavoriteService;
import com.office.shopping.service.ProductService;
import com.office.shopping.controller.ButtonStyle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;

/**
 * 我的收藏对话框
 * <p>
 * 显示用户已收藏的商品和店铺列表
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
    private String filterType; // 筛选类型：product、shop、null（全部）

    public MyFavoritesDialog(JFrame parent, User user) {
        this(parent, user, null);
    }

    public MyFavoritesDialog(JFrame parent, User user, String type) {
        super(parent, "我的收藏", true);
        this.currentUser = user;
        this.filterType = type;
        initUI();
    }

    private void initUI() {
        setSize(900, 600);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        // 顶部标题
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titleLabel = new JLabel("我的收藏");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        topPanel.add(titleLabel, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);

        // 中间内容区域
        favoritesPanel = new JPanel();
        favoritesPanel.setLayout(new BoxLayout(favoritesPanel, BoxLayout.Y_AXIS));
        favoritesPanel.setBackground(new Color(245, 245, 245));
        favoritesPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        // 加载收藏数据
        loadFavorites();

        JScrollPane scrollPane = new JScrollPane(favoritesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadFavorites() {
        // 获取店铺收藏
        List<User> favoriteShops = favoriteService.getUserFavoriteShops(currentUser.getId());

        // 获取商品收藏
        List<Product> favoriteProducts = favoriteService.getUserFavoriteProducts(currentUser.getId());

        // 根据筛选类型过滤
        boolean showShop = filterType == null || "shop".equals(filterType);
        boolean showProduct = filterType == null || "product".equals(filterType);

        // 检查是否有数据
        boolean hasShopData = showShop && !favoriteShops.isEmpty();
        boolean hasProductData = showProduct && !favoriteProducts.isEmpty();

        if (!hasShopData && !hasProductData) {
            String emptyText = "";
            if ("product".equals(filterType)) {
                emptyText = "暂无商品收藏";
            } else if ("shop".equals(filterType)) {
                emptyText = "暂无店铺收藏";
            } else {
                emptyText = "暂无收藏";
            }
            JLabel emptyLabel = new JLabel(emptyText);
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
            favoritesPanel.add(emptyLabel);
            return;
        }

        // 显示店铺收藏
        if (showShop && !favoriteShops.isEmpty()) {
            favoritesPanel.add(createSectionTitle("收藏的店铺"));
            favoritesPanel.add(Box.createVerticalStrut(15));

            JPanel shopListPanel = new JPanel();
            shopListPanel.setLayout(new GridLayout(1, 0, 15, 0));
            shopListPanel.setBackground(new Color(245, 245, 245));

            for (User shop : favoriteShops) {
                shopListPanel.add(createShopCard(shop));
            }

            favoritesPanel.add(shopListPanel);
            favoritesPanel.add(Box.createVerticalStrut(25));
        }

        // 显示商品收藏
        if (showProduct && !favoriteProducts.isEmpty()) {
            favoritesPanel.add(createSectionTitle("收藏的商品"));
            favoritesPanel.add(Box.createVerticalStrut(15));

            JPanel productListPanel = new JPanel();
            productListPanel.setLayout(new GridLayout(0, 3, 15, 15));
            productListPanel.setBackground(new Color(245, 245, 245));

            for (Product product : favoriteProducts) {
                productListPanel.add(createProductCard(product));
            }

            // 当商品数量大于0且小于6时，添加空卡片补充到6个
            int productCount = favoriteProducts.size();
            if (productCount > 0 && productCount < 6) {
                for (int i = productCount; i < 6; i++) {
                    JPanel emptyCard = new JPanel();
                    emptyCard.setBackground(new Color(245, 245, 245));
                    emptyCard.setBorder(BorderFactory.createEmptyBorder());
                    emptyCard.setPreferredSize(new Dimension(250, 230));
                    productListPanel.add(emptyCard);
                }
            }

            favoritesPanel.add(productListPanel);
        }
    }

    /**
     * 创建分区标题
     */
    private JLabel createSectionTitle(String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("微软雅黑", Font.BOLD, 16));
        label.setForeground(Color.BLACK);
        return label;
    }

    /**
     * 创建店铺卡片
     */
    private JPanel createShopCard(User shop) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        card.setPreferredSize(new Dimension(200, 120));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 店铺头像
        JPanel avatarPanel = new JPanel();
        avatarPanel.setLayout(new BorderLayout());
        avatarPanel.setPreferredSize(new Dimension(200, 80));

        JLabel avatarLabel = new JLabel();
        avatarLabel.setHorizontalAlignment(JLabel.CENTER);
        avatarLabel.setVerticalAlignment(JLabel.CENTER);

        String avatarPath = "img/userimg/" + shop.getId() + ".png";
        File avatarFile = new File(avatarPath);
        if (avatarFile.exists()) {
            ImageIcon avatarIcon = new ImageIcon(avatarPath);
            Image scaledAvatar = avatarIcon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(scaledAvatar));
        } else {
            avatarLabel.setText("店铺");
            avatarLabel.setFont(new Font("微软雅黑", Font.PLAIN, 20));
            avatarLabel.setForeground(Color.GRAY);
        }
        avatarPanel.add(avatarLabel, BorderLayout.CENTER);
        card.add(avatarPanel, BorderLayout.NORTH);

        // 店铺名称
        JLabel nameLabel = new JLabel(shop.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        nameLabel.setForeground(Color.BLACK);
        nameLabel.setHorizontalAlignment(JLabel.CENTER);
        nameLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        card.add(nameLabel, BorderLayout.SOUTH);

        // 点击事件
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                ShopDetailDialog dialog = new ShopDetailDialog(
                        (JFrame) SwingUtilities.getWindowAncestor(MyFavoritesDialog.this),
                        currentUser, shop.getId());
                dialog.setVisible(true);
            }
        });

        return card;
    }

    /**
     * 创建商品卡片
     */
    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        card.setPreferredSize(new Dimension(250, 230));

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

        // 商品信息和操作按钮放在一个垂直面板中
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(Color.WHITE);

        // 商品信息
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BorderLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 5, 10));

        JLabel nameLabel = new JLabel(product.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        nameLabel.setForeground(Color.BLACK);
        nameLabel.setHorizontalAlignment(JLabel.LEFT);
        infoPanel.add(nameLabel, BorderLayout.WEST);

        JLabel priceLabel = new JLabel("¥" + product.getPrice());
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        priceLabel.setForeground(Color.RED);
        infoPanel.add(priceLabel, BorderLayout.EAST);

        bottomPanel.add(infoPanel);

        // 底部操作按钮
        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JButton viewBtn = new JButton("查看详情");
        viewBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        viewBtn.setBackground(new Color(52, 152, 219));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setBorder(null);
        viewBtn.setPreferredSize(new Dimension(80, 25));
        viewBtn.addActionListener(e -> {
            ProductDetailDialog dialog = new ProductDetailDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(MyFavoritesDialog.this),
                    product, currentUser);
            dialog.setVisible(true);
        });
        actionPanel.add(viewBtn);

        JButton removeBtn = new JButton("取消收藏");
        removeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        removeBtn.setBackground(new Color(245, 245, 245));
        removeBtn.setForeground(Color.BLACK);
        removeBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        removeBtn.setPreferredSize(new Dimension(80, 25));
        removeBtn.addActionListener(e -> {
            favoriteService.removeProductFavorite(currentUser.getId(), product.getId());
            JOptionPane.showMessageDialog(MyFavoritesDialog.this, "已取消收藏", "提示", JOptionPane.INFORMATION_MESSAGE);
            // 刷新页面
            favoritesPanel.removeAll();
            loadFavorites();
            favoritesPanel.revalidate();
            favoritesPanel.repaint();
        });
        actionPanel.add(removeBtn);

        bottomPanel.add(actionPanel);

        card.add(bottomPanel, BorderLayout.SOUTH);

        return card;
    }
}