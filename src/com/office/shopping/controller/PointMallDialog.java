package com.office.shopping.controller;

import com.office.shopping.model.User;
import com.office.shopping.model.PointProduct;
import com.office.shopping.dao.PointProductDAO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PointMallDialog extends JDialog {

    private User currentUser;
    private PointProductDAO productDAO = new PointProductDAO();
    private JPanel productPanel;

    // 配色方案
    private static final Color PRIMARY_COLOR = new Color(41, 105, 176);
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private static final Color WARNING_COLOR = new Color(255, 193, 7);
    private static final Color DANGER_COLOR = new Color(220, 53, 69);
    private static final Color BG_COLOR = new Color(245, 245, 245);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    private static final Color TEXT_SECONDARY = new Color(62, 68, 75);
    private static final Color TEXT_LIGHT = new Color(108, 117, 125);
    private static final Color BORDER_COLOR = new Color(206, 212, 218);

    // 商品类别映射
    private static final String[] CATEGORIES = { "全部", "office_supplies", "digital", "home", "clothing", "food",
            "beauty", "other" };
    private static final String[] CATEGORY_DISPLAY = { "全部", "办公用品", "数码产品", "家居用品", "服装配饰", "食品饮料", "美妆护肤", "其他" };

    public PointMallDialog(JFrame parent, User user) {
        super(parent, "积分商城", true);
        this.currentUser = user;
        setSize(1024, 800);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        // 顶部栏：用户积分信息
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(PRIMARY_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("积分商城");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel pointsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pointsPanel.setBackground(PRIMARY_COLOR);

        JLabel pointsLabel = new JLabel("我的积分: ");
        pointsLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        pointsLabel.setForeground(Color.WHITE);
        pointsPanel.add(pointsLabel);

        JLabel pointsValue = new JLabel(String.valueOf(currentUser.getPoints()));
        pointsValue.setFont(new Font("微软雅黑", Font.BOLD, 18));
        pointsValue.setForeground(new Color(255, 215, 0));
        pointsPanel.add(pointsValue);

        JLabel pointsUnit = new JLabel(" 积分");
        pointsUnit.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        pointsUnit.setForeground(Color.WHITE);
        pointsPanel.add(pointsUnit);

        topPanel.add(pointsPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 主内容区域（包含筛选栏和商品列表）
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(BG_COLOR);

        // 筛选栏
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(CARD_BG);
        filterPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // 类别筛选
        JLabel categoryLabel = new JLabel("商品类别:");
        categoryLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        categoryLabel.setForeground(TEXT_SECONDARY);
        filterPanel.add(categoryLabel);

        JComboBox<String> categoryCombo = new JComboBox<>(CATEGORY_DISPLAY);
        categoryCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        categoryCombo.setPreferredSize(new Dimension(120, 26));
        filterPanel.add(categoryCombo);

        // 积分区间筛选
        JLabel pointsRangeLabel = new JLabel("积分区间:");
        pointsRangeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        pointsRangeLabel.setForeground(TEXT_SECONDARY);
        filterPanel.add(pointsRangeLabel);

        String[] ranges = { "全部", "0-500", "500-1000", "1000-2000", "2000以上" };
        JComboBox<String> rangeCombo = new JComboBox<>(ranges);
        rangeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        rangeCombo.setPreferredSize(new Dimension(100, 26));
        filterPanel.add(rangeCombo);

        // 排序方式
        JLabel sortLabel = new JLabel("排序方式:");
        sortLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        sortLabel.setForeground(TEXT_SECONDARY);
        filterPanel.add(sortLabel);

        String[] sorts = { "默认", "积分从低到高", "积分从高到低", "库存从多到少" };
        JComboBox<String> sortCombo = new JComboBox<>(sorts);
        sortCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        sortCombo.setPreferredSize(new Dimension(130, 26));
        filterPanel.add(sortCombo);

        // 搜索框
        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchField.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        searchField.setPreferredSize(new Dimension(180, 26));
        searchField.setForeground(TEXT_LIGHT);
        searchField.setText("搜索商品...");
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if ("搜索商品...".equals(searchField.getText())) {
                    searchField.setText("");
                    searchField.setForeground(TEXT_PRIMARY);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("搜索商品...");
                    searchField.setForeground(TEXT_LIGHT);
                }
            }
        });
        filterPanel.add(searchField);

        JButton searchBtn = new JButton("搜索");
        searchBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchBtn.setBackground(PRIMARY_COLOR);
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorder(null);
        searchBtn.setPreferredSize(new Dimension(60, 26));
        filterPanel.add(searchBtn);

        mainContent.add(filterPanel, BorderLayout.NORTH);

        // 商品列表区域
        productPanel = new JPanel();
        productPanel.setLayout(new GridLayout(0, 4, 15, 15));
        productPanel.setBackground(BG_COLOR);
        productPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 初始加载商品
        refreshProducts(null, "全部", "全部", "默认");

        JScrollPane scrollPane = new JScrollPane(productPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainContent.add(scrollPane, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);

        // 添加筛选事件监听器
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().equals("搜索商品...") ? "" : searchField.getText();
            refreshProducts(keyword, (String) categoryCombo.getSelectedItem(),
                    (String) rangeCombo.getSelectedItem(), (String) sortCombo.getSelectedItem());
        });

        categoryCombo.addActionListener(e -> {
            String keyword = searchField.getText().equals("搜索商品...") ? "" : searchField.getText();
            refreshProducts(keyword, (String) categoryCombo.getSelectedItem(),
                    (String) rangeCombo.getSelectedItem(), (String) sortCombo.getSelectedItem());
        });

        rangeCombo.addActionListener(e -> {
            String keyword = searchField.getText().equals("搜索商品...") ? "" : searchField.getText();
            refreshProducts(keyword, (String) categoryCombo.getSelectedItem(),
                    (String) rangeCombo.getSelectedItem(), (String) sortCombo.getSelectedItem());
        });

        sortCombo.addActionListener(e -> {
            String keyword = searchField.getText().equals("搜索商品...") ? "" : searchField.getText();
            refreshProducts(keyword, (String) categoryCombo.getSelectedItem(),
                    (String) rangeCombo.getSelectedItem(), (String) sortCombo.getSelectedItem());
        });

        // 回车键搜索
        searchField.addActionListener(e -> {
            String keyword = searchField.getText().equals("搜索商品...") ? "" : searchField.getText();
            refreshProducts(keyword, (String) categoryCombo.getSelectedItem(),
                    (String) rangeCombo.getSelectedItem(), (String) sortCombo.getSelectedItem());
        });
    }

    private void refreshProducts(String keyword, String category, String range, String sort) {
        // 清空商品面板
        productPanel.removeAll();

        // 从数据库获取所有商品
        List<PointProduct> products = productDAO.getAllProducts();

        // 过滤上架商品
        List<PointProduct> filteredProducts = new ArrayList<>();
        for (PointProduct product : products) {
            if ("on_shelf".equals(product.getStatus())) {
                filteredProducts.add(product);
            }
        }

        // 搜索关键词过滤
        if (keyword != null && !keyword.isEmpty()) {
            List<PointProduct> temp = new ArrayList<>();
            for (PointProduct product : filteredProducts) {
                if (product.getName().toLowerCase().contains(keyword.toLowerCase()) ||
                        (product.getDescription() != null
                                && product.getDescription().toLowerCase().contains(keyword.toLowerCase()))) {
                    temp.add(product);
                }
            }
            filteredProducts = temp;
        }

        // 分类过滤
        if (!"全部".equals(category)) {
            String enCategory = categoryToEnglish(category);
            List<PointProduct> temp = new ArrayList<>();
            for (PointProduct product : filteredProducts) {
                if (enCategory.equals(product.getCategory())) {
                    temp.add(product);
                }
            }
            filteredProducts = temp;
        }

        // 积分区间过滤
        if (!"全部".equals(range)) {
            List<PointProduct> temp = new ArrayList<>();
            int minPoints = 0, maxPoints = Integer.MAX_VALUE;
            switch (range) {
                case "0-500":
                    maxPoints = 500;
                    break;
                case "500-1000":
                    minPoints = 500;
                    maxPoints = 1000;
                    break;
                case "1000-2000":
                    minPoints = 1000;
                    maxPoints = 2000;
                    break;
                case "2000以上":
                    minPoints = 2000;
                    break;
            }
            for (PointProduct product : filteredProducts) {
                if (product.getPoints() >= minPoints && product.getPoints() <= maxPoints) {
                    temp.add(product);
                }
            }
            filteredProducts = temp;
        }

        // 排序
        switch (sort) {
            case "积分从低到高":
                filteredProducts.sort(Comparator.comparingInt(PointProduct::getPoints));
                break;
            case "积分从高到低":
                filteredProducts.sort((a, b) -> Integer.compare(b.getPoints(), a.getPoints()));
                break;
            case "库存从多到少":
                filteredProducts.sort((a, b) -> Integer.compare(b.getStock(), a.getStock()));
                break;
            default:
                // 默认按上架时间排序
                filteredProducts.sort((a, b) -> {
                    if (a.getShelfTime() == null)
                        return 1;
                    if (b.getShelfTime() == null)
                        return -1;
                    return b.getShelfTime().compareTo(a.getShelfTime());
                });
        }

        // 添加商品卡片
        if (filteredProducts.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无符合条件的积分商品");
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            emptyLabel.setForeground(TEXT_LIGHT);
            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            emptyLabel.setVerticalAlignment(JLabel.CENTER);
            productPanel.add(emptyLabel);
        } else {
            for (PointProduct product : filteredProducts) {
                productPanel.add(createProductCard(product));
            }
        }

        // 刷新UI
        productPanel.revalidate();
        productPanel.repaint();
    }

    private JPanel createProductCard(PointProduct product) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        card.setPreferredSize(new Dimension(220, 280));

        // 商品图片区域
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new BorderLayout());
        imagePanel.setBackground(new Color(248, 249, 250));
        imagePanel.setPreferredSize(new Dimension(220, 160));

        JLabel imageLabel = new JLabel();
        if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
            File imgFile = new File(product.getImagePath());
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(product.getImagePath());
                Image img = icon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(img));
            } else {
                imageLabel.setIcon(new ImageIcon("img/mall/default.png"));
            }
        } else {
            imageLabel.setIcon(new ImageIcon("img/mall/default.png"));
        }
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        // 库存标签
        if (product.getStock() < 50) {
            JLabel stockLabel = new JLabel("仅剩 " + product.getStock() + " 件");
            stockLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
            stockLabel.setBackground(DANGER_COLOR);
            stockLabel.setForeground(Color.WHITE);
            stockLabel.setOpaque(true);
            stockLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            stockLabel.setHorizontalAlignment(JLabel.CENTER);
            imagePanel.add(stockLabel, BorderLayout.SOUTH);
        }

        card.add(imagePanel, BorderLayout.NORTH);

        // 商品信息区域
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(CARD_BG);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 商品名称
        JLabel nameLabel = new JLabel(product.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nameLabel.setForeground(TEXT_PRIMARY);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(5));

        // 商品描述
        JLabel descLabel = new JLabel(product.getDescription());
        descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        descLabel.setForeground(TEXT_LIGHT);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descLabel.setMaximumSize(new Dimension(180, 30));
        descLabel.setVerticalAlignment(JLabel.TOP);
        infoPanel.add(descLabel);
        infoPanel.add(Box.createVerticalStrut(10));

        // 积分价格
        JPanel pointsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pointsPanel.setBackground(CARD_BG);

        JLabel pointsIcon = new JLabel("积分:");
        pointsIcon.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        pointsIcon.setForeground(WARNING_COLOR);
        pointsPanel.add(pointsIcon);

        JLabel pointsValue = new JLabel(String.valueOf(product.getPoints()));
        pointsValue.setFont(new Font("微软雅黑", Font.BOLD, 18));
        pointsValue.setForeground(WARNING_COLOR);
        pointsPanel.add(pointsValue);

        infoPanel.add(pointsPanel);
        infoPanel.add(Box.createVerticalStrut(10));

        // 兑换按钮
        JButton exchangeBtn = new JButton("立即兑换");
        exchangeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        if (currentUser.getPoints() >= product.getPoints() && product.getStock() > 0) {
            exchangeBtn.setBackground(SUCCESS_COLOR);
            exchangeBtn.setForeground(Color.WHITE);
            exchangeBtn.setEnabled(true);
            exchangeBtn.addActionListener(e -> handleExchange(product));
        } else {
            exchangeBtn.setBackground(TEXT_LIGHT);
            exchangeBtn.setForeground(Color.WHITE);
            exchangeBtn.setEnabled(false);
        }

        exchangeBtn.setBorder(null);
        exchangeBtn.setPreferredSize(new Dimension(120, 28));
        exchangeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(exchangeBtn);

        card.add(infoPanel, BorderLayout.CENTER);

        return card;
    }

    private void handleExchange(PointProduct product) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确认使用 " + product.getPoints() + " 积分兑换 " + product.getName() + " 吗？",
                "确认兑换", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this,
                    "兑换成功！\n商品: " + product.getName() + "\n消耗积分: " + product.getPoints(),
                    "兑换成功", JOptionPane.INFORMATION_MESSAGE);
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
}
