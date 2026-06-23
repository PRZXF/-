package com.office.shopping.controller;

import com.office.shopping.dao.DBUtil;
import com.office.shopping.model.Product;
import com.office.shopping.model.User;
import com.office.shopping.service.ProductService;
import com.office.shopping.util.AIRecognitionClient;
import com.office.shopping.util.AIRecognitionClient.RecognitionResponse;
import com.office.shopping.util.AIRecognitionClient.RecognitionResult;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * AI识物对话框
 * 上传图片进行AI识别并搜索相关商品
 */
public class AIRecognitionDialog extends JDialog {

    private User currentUser;
    private ProductService productService;

    private JLabel imageLabel;
    private JButton uploadButton;
    private JButton recognizeButton;
    private JButton searchButton;
    private JTextArea resultArea;
    private JPanel resultsPanel;
    private JLabel statusLabel;

    // 纠正功能组件
    private JTextField correctInputField;
    private JButton correctUploadButton;

    private File selectedImageFile;
    private RecognitionResult selectedResult;
    private List<String> productKeywords; // 商品关键词列表

    public AIRecognitionDialog(Frame parent, User user) {
        super(parent, "AI识物", true);
        this.currentUser = user;
        this.productService = new ProductService();

        initializeComponents();
        setupLayout();
        setupEventListeners();

        setSize(900, 700);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /**
     * 初始化组件
     */
    private void initializeComponents() {
        imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(300, 300));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        imageLabel.setText("<html><div style='text-align:center; color:#999;'>点击下方按钮<br>上传图片</div></html>");

        uploadButton = new JButton("上传图片");
        uploadButton.setFont(new Font("宋体", Font.PLAIN, 14));
        uploadButton.setBackground(new Color(59, 130, 246));
        uploadButton.setForeground(Color.WHITE);
        uploadButton.setPreferredSize(new Dimension(120, 40));

        recognizeButton = new JButton("开始识别");
        recognizeButton.setFont(new Font("宋体", Font.PLAIN, 14));
        recognizeButton.setBackground(new Color(34, 197, 94));
        recognizeButton.setForeground(Color.WHITE);
        recognizeButton.setPreferredSize(new Dimension(120, 40));
        recognizeButton.setEnabled(false);

        searchButton = new JButton("搜索商品");
        searchButton.setFont(new Font("宋体", Font.PLAIN, 14));
        searchButton.setBackground(new Color(249, 115, 22));
        searchButton.setForeground(Color.WHITE);
        searchButton.setPreferredSize(new Dimension(120, 40));
        searchButton.setEnabled(false);

        resultArea = new JTextArea();
        resultArea.setFont(new Font("宋体", Font.PLAIN, 14));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(Color.WHITE);

        statusLabel = new JLabel("提示：请上传要识别的图片");
        statusLabel.setFont(new Font("宋体", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 100, 100));

        // 纠正功能组件
        correctInputField = new JTextField();
        correctInputField.setFont(new Font("宋体", Font.PLAIN, 14));
        correctInputField.setEnabled(false);
        correctInputField.setEditable(true); // 确保可编辑

        correctUploadButton = new JButton("上传纠正");
        correctUploadButton.setFont(new Font("宋体", Font.PLAIN, 12));
        correctUploadButton.setBackground(new Color(156, 39, 176));
        correctUploadButton.setForeground(Color.WHITE);
        correctUploadButton.setEnabled(false);
    }

    /**
     * 设置布局
     */
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));

        // 标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(139, 92, 246)); // 紫色主题
        titlePanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("AI智能识物");
        titleLabel.setFont(new Font("宋体", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel, BorderLayout.WEST);

        JLabel subtitleLabel = new JLabel("上传图片，AI自动识别物品并搜索相关商品");
        subtitleLabel.setFont(new Font("宋体", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(200, 220, 255));
        titlePanel.add(subtitleLabel, BorderLayout.EAST);

        add(titlePanel, BorderLayout.NORTH);

        // 主内容面板
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        // 左侧：图片上传区域
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setPreferredSize(new Dimension(350, 400));

        // 图片显示区域
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBackground(Color.WHITE);
        imagePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "图片预览",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("宋体", Font.PLAIN, 12)));
        imagePanel.add(imageLabel, BorderLayout.CENTER);
        leftPanel.add(imagePanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(uploadButton);
        buttonPanel.add(recognizeButton);
        buttonPanel.add(searchButton);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(leftPanel, BorderLayout.WEST);

        // 右侧：识别结果区域
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5)); // 减小间距从10到5
        rightPanel.setBackground(Color.WHITE);

        // 上部分：识别结果和纠正区域
        JPanel topPanel = new JPanel(new BorderLayout(5, 0));
        topPanel.setBackground(Color.WHITE);

        // 识别结果标题
        JLabel resultTitleLabel = new JLabel("识别结果");
        resultTitleLabel.setFont(new Font("宋体", Font.BOLD, 16));
        resultTitleLabel.setBorder(new EmptyBorder(0, 0, 5, 0));
        topPanel.add(resultTitleLabel, BorderLayout.NORTH);

        // 识别结果滚动面板（宽度减少一半）
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setPreferredSize(new Dimension(220, 180)); // 高度从90增加到180
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        topPanel.add(scrollPane, BorderLayout.CENTER);

        // 纠正面板
        JPanel correctPanel = new JPanel(new BorderLayout(5, 5));
        correctPanel.setBackground(new Color(255, 248, 220)); // 浅黄色背景
        correctPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 193, 7)),
                new EmptyBorder(10, 10, 10, 10)));
        correctPanel.setPreferredSize(new Dimension(220, 180)); // 高度从90增加到180

        JLabel correctTitleLabel = new JLabel("识别有误？感谢纠正");
        correctTitleLabel.setFont(new Font("宋体", Font.BOLD, 14));
        correctTitleLabel.setForeground(new Color(156, 39, 176));
        correctPanel.add(correctTitleLabel, BorderLayout.NORTH);

        correctInputField.setToolTipText("请输入正确的物品名称");
        correctPanel.add(correctInputField, BorderLayout.CENTER);

        correctUploadButton.setPreferredSize(new Dimension(100, 30));
        JPanel correctButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        correctButtonPanel.setBackground(new Color(255, 248, 220));
        correctButtonPanel.add(correctUploadButton);
        correctPanel.add(correctButtonPanel, BorderLayout.SOUTH);

        topPanel.add(correctPanel, BorderLayout.EAST);

        rightPanel.add(topPanel, BorderLayout.NORTH);

        // 商品搜索结果面板
        JScrollPane resultsScrollPane = new JScrollPane(resultsPanel);
        resultsScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "相关商品",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("宋体", Font.PLAIN, 12)));
        resultsScrollPane.setPreferredSize(new Dimension(450, 250)); // 加高1/4（从200增加到250）
        rightPanel.add(resultsScrollPane, BorderLayout.SOUTH);

        mainPanel.add(rightPanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // 底部状态栏
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(240, 240, 240));
        statusPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        statusPanel.add(statusLabel, BorderLayout.WEST);
        add(statusPanel, BorderLayout.SOUTH);
    }

    /**
     * 设置事件监听器
     */
    private void setupEventListeners() {
        // 上传图片按钮
        uploadButton.addActionListener(e -> uploadImage());

        // 识别按钮
        recognizeButton.addActionListener(e -> recognizeImage());

        // 搜索商品按钮
        searchButton.addActionListener(e -> searchProducts());

        // 纠正上传按钮
        correctUploadButton.addActionListener(e -> uploadCorrection());
    }

    /**
     * 上传图片
     */
    private void uploadImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择图片");
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                "图片文件 (*.jpg, *.jpeg, *.png, *.gif, *.bmp)",
                "jpg", "jpeg", "png", "gif", "bmp"));

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = fileChooser.getSelectedFile();

            try {
                // 显示图片预览
                BufferedImage image = ImageIO.read(selectedImageFile);
                if (image != null) {
                    // 缩放图片以适应标签大小
                    int width = 280;
                    int height = 280;
                    double ratio = Math.min((double) width / image.getWidth(), (double) height / image.getHeight());
                    int scaledWidth = (int) (image.getWidth() * ratio);
                    int scaledHeight = (int) (image.getHeight() * ratio);

                    Image scaledImage = image.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
                    ImageIcon icon = new ImageIcon(scaledImage);
                    imageLabel.setText("");
                    imageLabel.setIcon(icon);

                    // 启用识别按钮
                    recognizeButton.setEnabled(true);
                    searchButton.setEnabled(false);
                    resultArea.setText("图片已上传，点击\"开始识别\"按钮进行AI识别。");
                    resultsPanel.removeAll();
                    resultsPanel.revalidate();
                    resultsPanel.repaint();

                    statusLabel.setText("图片已加载: " + selectedImageFile.getName());
                } else {
                    JOptionPane.showMessageDialog(this, "无法读取图片文件", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "读取图片失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 识别图片
     */
    private void recognizeImage() {
        if (selectedImageFile == null) {
            JOptionPane.showMessageDialog(this, "请先上传图片", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 显示加载状态
        resultArea.setText("正在识别中，请稍候...\n（首次运行可能需要下载模型，请耐心等待）");
        recognizeButton.setEnabled(false);
        uploadButton.setEnabled(false);
        statusLabel.setText("正在调用AI识别...");

        // 在后台线程执行识别
        new Thread(() -> {
            RecognitionResponse response = AIRecognitionClient.recognizeImage(selectedImageFile.getAbsolutePath());

            // 在EDT线程更新UI
            SwingUtilities.invokeLater(() -> {
                if (response.isSuccess()) {
                    displayRecognitionResults(response);
                    searchButton.setEnabled(true);
                    // 启用纠正功能
                    correctInputField.setEnabled(true);
                    correctUploadButton.setEnabled(true);
                    statusLabel.setText("识别完成！正在搜索相关商品...");
                    // 自动调用搜索商品方法
                    searchProducts();
                } else {
                    resultArea.setText("识别失败: " + response.getError());
                    statusLabel.setText("识别失败，请重试");
                }

                recognizeButton.setEnabled(true);
                uploadButton.setEnabled(true);
            });
        }).start();
    }

    /**
     * 显示识别结果
     */
    private void displayRecognitionResults(RecognitionResponse response) {
        StringBuilder sb = new StringBuilder();

        if (response.getPredictions() != null && !response.getPredictions().isEmpty()) {
            // 保存商品关键词
            this.productKeywords = response.getProductKeywords();

            // 只显示最佳匹配
            RecognitionResult best = response.getBestMatch();
            if (best != null) {
                String displayLabel = (best.getChineseLabel() != null && !best.getChineseLabel().isEmpty())
                        ? best.getChineseLabel()
                        : best.getLabel();
                sb.append("最佳匹配: ").append(displayLabel);
            }
        } else {
            sb.append("未能识别图片内容");
        }

        resultArea.setText(sb.toString());
    }

    /**
     * 搜索相关商品
     * 使用识别结果中的关键词搜索商品数据库
     */
    private void searchProducts() {
        if (selectedImageFile == null) {
            JOptionPane.showMessageDialog(this, "请先上传并识别图片", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 清空结果面板
        resultsPanel.removeAll();

        // 添加加载提示
        JLabel loadingLabel = new JLabel("正在搜索商品...");
        loadingLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        loadingLabel.setForeground(Color.GRAY);
        loadingLabel.setBorder(new EmptyBorder(20, 20, 20, 20));
        resultsPanel.add(loadingLabel);
        resultsPanel.revalidate();
        resultsPanel.repaint();

        statusLabel.setText("正在搜索相关商品...");

        // 在后台线程执行搜索
        new Thread(() -> {
            // 使用关键词搜索商品
            List<Product> products = null;

            if (productKeywords != null && !productKeywords.isEmpty()) {
                // 优先使用识别出的商品关键词搜索（同时尝试英文和中文翻译）
                for (String keyword : productKeywords) {
                    // 先尝试原关键词搜索
                    products = productService.searchProducts(keyword);
                    if (products != null && !products.isEmpty()) {
                        System.out.println("使用关键词搜索成功: " + keyword);
                        break;
                    }

                    // 如果没找到，尝试中文翻译搜索
                    String chineseKeyword = translateKeyword(keyword);
                    if (!chineseKeyword.equals(keyword)) { // 只有当翻译结果不同时才尝试
                        products = productService.searchProducts(chineseKeyword);
                        if (products != null && !products.isEmpty()) {
                            System.out.println("使用中文翻译搜索成功: " + keyword + " -> " + chineseKeyword);
                            break;
                        }
                    }
                }
            }

            // 如果关键词没找到，使用最佳匹配标签搜索
            if (products == null || products.isEmpty()) {
                RecognitionResponse response = AIRecognitionClient.recognizeImage(selectedImageFile.getAbsolutePath());
                if (response.isSuccess() && response.getBestMatch() != null) {
                    String bestLabel = response.getBestMatch().getLabel();

                    // 先尝试原标签搜索
                    products = productService.searchProducts(bestLabel);
                    System.out.println("使用最佳标签搜索: " + bestLabel);

                    // 如果没找到，尝试中文翻译
                    if (products == null || products.isEmpty()) {
                        String chineseLabel = translateKeyword(bestLabel);
                        if (!chineseLabel.equals(bestLabel)) {
                            products = productService.searchProducts(chineseLabel);
                            System.out.println("使用最佳标签中文翻译搜索: " + bestLabel + " -> " + chineseLabel);
                        }
                    }
                }
            }

            // 将products赋值给final变量用于lambda表达式
            final List<Product> finalProducts = products;

            // 在EDT线程更新UI
            SwingUtilities.invokeLater(() -> {
                resultsPanel.removeAll();

                if (finalProducts != null && !finalProducts.isEmpty()) {
                    displayProductResults(finalProducts);
                    statusLabel.setText("找到 " + finalProducts.size() + " 个相关商品");
                } else {
                    JLabel noResultLabel = new JLabel("未找到相关商品");
                    noResultLabel.setFont(new Font("宋体", Font.PLAIN, 14));
                    noResultLabel.setForeground(Color.GRAY);
                    noResultLabel.setBorder(new EmptyBorder(20, 20, 20, 20));
                    resultsPanel.add(noResultLabel);
                    statusLabel.setText("未找到相关商品，请尝试其他图片");
                }

                resultsPanel.revalidate();
                resultsPanel.repaint();
            });
        }).start();
    }

    /**
     * 关键词翻译（简单版本）
     */
    private String translateKeyword(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return keyword;
        }

        java.util.Map<String, String> translations = new java.util.HashMap<>();

        // 电子设备相关
        translations.put("laptop", "笔记本电脑");
        translations.put("notebook", "笔记本电脑");
        translations.put("computer", "电脑");
        translations.put("phone", "手机");
        translations.put("mobile", "手机");
        translations.put("tablet", "平板电脑");
        translations.put("ipad", "iPad");
        translations.put("keyboard", "键盘");
        translations.put("mouse", "鼠标");
        translations.put("monitor", "显示器");
        translations.put("screen", "屏幕");
        translations.put("headphones", "耳机");
        translations.put("camera", "相机");
        translations.put("television", "电视");
        translations.put("tv", "电视");
        translations.put("smartphone", "智能手机");
        translations.put("watch", "手表");

        // 服装相关
        translations.put("shirt", "衬衫");
        translations.put("t-shirt", "T恤");
        translations.put("coat", "外套");
        translations.put("jacket", "夹克");
        translations.put("dress", "连衣裙");
        translations.put("pants", "裤子");
        translations.put("jeans", "牛仔裤");
        translations.put("shoes", "鞋子");
        translations.put("sneakers", "运动鞋");
        translations.put("boots", "靴子");

        // 食物相关
        translations.put("food", "食物");
        translations.put("apple", "苹果");
        translations.put("banana", "香蕉");
        translations.put("orange", "橙子");
        translations.put("pizza", "披萨");
        translations.put("cake", "蛋糕");
        translations.put("bread", "面包");

        // 家具相关
        translations.put("chair", "椅子");
        translations.put("table", "桌子");
        translations.put("desk", "书桌");
        translations.put("bed", "床");
        translations.put("sofa", "沙发");

        // 其他
        translations.put("book", "书");
        translations.put("bag", "包");
        translations.put("backpack", "背包");
        translations.put("toy", "玩具");
        translations.put("ball", "球");
        translations.put("basketball", "篮球");
        translations.put("football", "足球");
        translations.put("soccer", "足球");

        String result = translations.get(keyword.toLowerCase());
        return result != null ? result : keyword;
    }

    /**
     * 显示商品搜索结果
     */
    private void displayProductResults(List<Product> products) {
        resultsPanel.removeAll();

        for (Product product : products) {
            JPanel productCard = createProductCard(product);
            resultsPanel.add(productCard);
            resultsPanel.add(Box.createVerticalStrut(10));
        }
    }

    /**
     * 创建商品卡片
     */
    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                new EmptyBorder(10, 10, 10, 10)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 商品图片
        JLabel imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(80, 80));
        try {
            if (product.getImage() != null && !product.getImage().isEmpty()) {
                File imageFile = new File(product.getImage());
                if (imageFile.exists()) {
                    ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
                    Image scaledImage = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
                    imageLabel.setIcon(new ImageIcon(scaledImage));
                } else {
                    imageLabel.setText("无图");
                    imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    imageLabel.setForeground(Color.GRAY);
                }
            } else {
                imageLabel.setText("无图");
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                imageLabel.setForeground(Color.GRAY);
            }
        } catch (Exception e) {
            imageLabel.setText("无图");
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imageLabel.setForeground(Color.GRAY);
        }
        card.add(imageLabel, BorderLayout.WEST);

        // 商品信息
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(product.getName());
        nameLabel.setFont(new Font("宋体", Font.BOLD, 14));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(nameLabel);

        JLabel priceLabel = new JLabel(String.format("¥%.2f", product.getPrice()));
        priceLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        priceLabel.setForeground(new Color(239, 68, 68));
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(priceLabel);

        JLabel stockLabel = new JLabel("库存: " + product.getStock());
        stockLabel.setFont(new Font("宋体", Font.PLAIN, 12));
        stockLabel.setForeground(Color.GRAY);
        stockLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(stockLabel);

        card.add(infoPanel, BorderLayout.CENTER);

        // 查看详情按钮
        JButton viewButton = new JButton("查看详情");
        viewButton.setFont(new Font("宋体", Font.PLAIN, 12));
        viewButton.setBackground(new Color(59, 130, 246));
        viewButton.setForeground(Color.WHITE);
        viewButton.addActionListener(e -> {
            // 不关闭AI识别界面，直接打开商品详情
            new ProductDetailDialog(null, product, currentUser).setVisible(true);
        });
        card.add(viewButton, BorderLayout.EAST);

        // 点击卡片查看详情
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 检查是否点击的是按钮区域
                if (e.getSource() == card && viewButton != null) {
                    Point point = SwingUtilities.convertPoint((Component) e.getSource(), e.getPoint(), card);
                    if (viewButton.getBounds().contains(point)) {
                        // 点击了按钮，不做任何操作（按钮事件会处理）
                        return;
                    }
                    // 不是点击按钮，打印日志
                    System.out.println("点击卡片，打开商品详情...");
                    // 不关闭AI识别界面，直接打开商品详情
                    new ProductDetailDialog(null, product, currentUser).setVisible(true);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(245, 245, 245));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
            }
        });

        return card;
    }

    /**
     * 上传纠正数据
     * 将用户纠正的图片和信息保存到指定文件夹和数据库
     */
    private void uploadCorrection() {
        if (selectedImageFile == null) {
            JOptionPane.showMessageDialog(this, "请先上传并识别图片", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 获取原始识别结果
        String originalResult = "";
        if (selectedResult != null) {
            originalResult = selectedResult.getLabel();
        }

        // 获取用户输入的纠正结果（可以为空）
        String correctLabel = correctInputField.getText().trim();

        try {
            // 创建纠正文件夹
            File correctionDir = new File("img/corrections");
            if (!correctionDir.exists()) {
                correctionDir.mkdirs();
            }

            // 生成文件名：当前时间精确到秒
            String timestamp = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date());
            String pngFileName = timestamp + ".png";
            File destFile = new File(correctionDir, pngFileName);

            // 读取原始图片并转换为PNG格式保存
            BufferedImage originalImage = ImageIO.read(selectedImageFile);
            if (originalImage == null) {
                throw new Exception("无法读取图片文件");
            }

            // 保存为PNG格式
            ImageIO.write(originalImage, "PNG", destFile);

            System.out.println("图片已保存为PNG格式: " + destFile.getAbsolutePath());

            // 保存到数据库
            saveToDatabase(destFile.getAbsolutePath(), originalResult, correctLabel);

            String message = "感谢您的纠正！\n图片已保存为PNG格式。\n";
            if (correctLabel.isEmpty()) {
                message += "未输入纠正结果，仅记录原始识别结果。";
            } else {
                message += "纠正结果已记录，等待管理员审核。";
            }

            JOptionPane.showMessageDialog(this,
                    message,
                    "提交成功",
                    JOptionPane.INFORMATION_MESSAGE);

            // 清空输入框
            correctInputField.setText("");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "上传失败: " + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 保存纠正数据到数据库
     */
    private void saveToDatabase(String imagePath, String originalResult, String correctResult) {
        String sql = "INSERT INTO ai_training_data (image_path, original_result, correct_result, user_id, " +
                "bbox_x, bbox_y, bbox_width, bbox_height, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, imagePath); // 图片路径
            pstmt.setString(2, originalResult); // 原始识别结果
            pstmt.setString(3, correctResult); // 纠正后的正确结果
            pstmt.setInt(4, currentUser != null ? currentUser.getId() : 0); // 用户ID
            pstmt.setDouble(5, 0.5); // 边界框中心X（归一化）
            pstmt.setDouble(6, 0.5); // 边界框中心Y（归一化）
            pstmt.setDouble(7, 1.0); // 边界框宽度（归一化）
            pstmt.setDouble(8, 1.0); // 边界框高度（归一化）
            pstmt.setString(9, "pending"); // 状态：待审核

            pstmt.executeUpdate();
            System.out.println("纠正数据已保存到数据库: " + imagePath);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("数据库保存失败: " + e.getMessage());
        }
    }
}
