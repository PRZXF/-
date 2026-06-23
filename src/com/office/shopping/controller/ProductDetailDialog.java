package com.office.shopping.controller;

import com.office.shopping.controller.ButtonStyle;
import com.office.shopping.model.Address;
import com.office.shopping.model.Coupon;
import com.office.shopping.model.Product;
import com.office.shopping.model.Review;
import com.office.shopping.model.User;
import com.office.shopping.service.AddressService;
import com.office.shopping.service.CartService;
import com.office.shopping.service.CouponService;
import com.office.shopping.service.FavoriteService;
import com.office.shopping.service.OrderService;
import com.office.shopping.service.ProductService;
import com.office.shopping.service.ReviewService;
import com.office.shopping.service.UserCouponService;
import com.office.shopping.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 商品详情对话框类
 * <p>
 * 用于显示商品的详细信息，包括图片、价格、库存、标签和描述
 * 支持用户选择数量并加入购物车
 * </p>
 * 
 * @author 系统开发团队
 * @version 1.0
 */
public class ProductDetailDialog extends JDialog {

    /** 当前用户对象 */
    private User currentUser;

    /** 当前商品对象 */
    private Product product;

    /** 购物车服务，用于添加商品到购物车 */
    private CartService cartService = new CartService();

    /** 订单服务，用于创建订单 */
    private OrderService orderService = new OrderService();

    /** 地址服务，用于获取用户地址 */
    private AddressService addressService = new AddressService();

    /** 商品服务，用于修改商品信息 */
    private ProductService productService = new ProductService();

    /** 优惠券服务，用于管理优惠券 */
    private CouponService couponService = new CouponService();

    /** 用户优惠券服务，用于领取优惠券 */
    private UserCouponService userCouponService = new UserCouponService();

    /** 收藏服务 */
    private FavoriteService favoriteService = new FavoriteService();

    /** 用户服务 */
    private UserService userService = new UserService();

    /** 评论服务 */
    private ReviewService reviewService = new ReviewService();

    /** 收藏按钮 */
    private JButton favoriteButton;

    /**
     * 构造方法
     * <p>
     * 初始化商品详情对话框，显示商品信息并提供加入购物车功能
     * </p>
     * 
     * @param parent  父窗口对象
     * @param product 商品对象
     * @param user    当前用户对象
     */
    public ProductDetailDialog(JFrame parent, Product product, User user) {
        this(parent, product, user, null);
    }

    /**
     * 构造方法（带控制器）
     * <p>
     * 初始化商品详情对话框，显示商品信息并提供加入购物车功能
     * </p>
     * 
     * @param parent         父窗口对象
     * @param product        商品对象
     * @param user           当前用户对象
     * @param mainController 主控制器
     */
    public ProductDetailDialog(JFrame parent, Product product, User user, MainController mainController) {
        // 调用父类构造方法，创建模态对话框，标题为"商品详情"
        super(parent, "商品详情", true);
        this.currentUser = user; // 保存当前用户对象
        this.product = product; // 保存当前商品对象

        // 设置对话框尺寸为900x700像素
        setSize(900, 700);
        setResizable(false); // 设置对话框不可调整大小
        setLocationRelativeTo(parent); // 将对话框居中显示在父窗口上
        setLayout(new BorderLayout()); // 设置布局管理器为边框布局

        // 创建顶部商品信息面板
        JPanel topPanel = new JPanel(); // 创建顶部面板
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS)); // 设置垂直盒子布局
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20)); // 设置面板边距

        // 创建店铺名称面板（左上角）
        JPanel shopPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        shopPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0)); // 设置底部间距

        JLabel shopLabel = new JLabel();
        User seller = userService.getUserById(product.getSellerId());
        String shopName = seller != null ? seller.getName() : "未知店铺";
        shopLabel.setText("店铺：" + shopName);
        shopLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        shopLabel.setForeground(new Color(52, 152, 219)); // 蓝色，表示可点击
        shopLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        shopLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (seller != null) {
                    ShopDetailDialog dialog = new ShopDetailDialog(
                            (JFrame) SwingUtilities.getWindowAncestor(ProductDetailDialog.this),
                            currentUser, seller.getId());
                    dialog.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(ProductDetailDialog.this,
                            "无法找到店铺信息", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        shopPanel.add(shopLabel);
        topPanel.add(shopPanel);

        // 创建商品信息主面板（图片+详情）
        JPanel mainPanel = new JPanel(new BorderLayout());

        // 创建左侧图片面板
        JPanel imagePanel = new JPanel(); // 创建图片面板
        imagePanel.setLayout(new BorderLayout()); // 设置图片面板布局为边框布局
        imagePanel.setPreferredSize(new Dimension(300, 300)); // 设置图片面板首选大小为300x300

        // 尝试加载商品对应的图片
        ImageIcon icon = null; // 初始化图片图标为空

        // 构建新的图片路径格式：img/goods/商家id/商品类别/商品id.png
        int sellerId = product.getSellerId(); // 获取卖家ID
        String category = product.getCategory(); // 获取商品类别
        int productId = product.getId(); // 获取商品ID

        // 处理商品类别，确保不为空
        if (category == null || category.isEmpty()) {
            category = "default"; // 如果类别为空，使用默认值
        }

        // 构建完整的图片路径
        String imagePath = "img/goods/" + sellerId + "/" + category + "/" + productId + ".png";
        File imageFile = new File(imagePath); // 创建文件对象

        // 检查图片文件是否存在
        if (imageFile.exists()) { // 判断文件是否存在
            icon = new ImageIcon(imagePath); // 加载图片
        }

        // 如果新路径方式找不到图片，尝试旧的方式作为回退
        if (icon == null) {
            // 尝试数据库中存储的图片路径
            String dbImagePath = product.getImage();
            if (dbImagePath != null && !dbImagePath.isEmpty()) {
                File dbFile = new File(dbImagePath);
                if (dbFile.exists()) {
                    icon = new ImageIcon(dbImagePath);
                }
            }

            // 如果数据库中的图片不存在，尝试通过描述查找
            if (icon == null) {
                String description = product.getDescription();
                if (description != null && !description.isEmpty()) {
                    String descPath = "img/goods/" + description + ".png";
                    File descFile = new File(descPath);
                    if (descFile.exists()) {
                        icon = new ImageIcon(descPath);
                    }
                }

                // 如果描述字段没有找到图片，尝试使用商品名称
                if (icon == null) {
                    String namePath = "img/goods/" + product.getName() + ".png";
                    File nameFile = new File(namePath);
                    if (nameFile.exists()) {
                        icon = new ImageIcon(namePath);
                    }
                }
            }
        }

        // 如果所有方式都找不到图片，使用默认图片
        if (icon == null) {
            icon = new ImageIcon("img/userimg/haven't_photo.png"); // 使用默认占位图片
        }

        // 缩放图片到合适大小
        Image scaledImage = icon.getImage().getScaledInstance(280, 280, Image.SCALE_SMOOTH); // 将图片缩放到280x280
        JLabel imageLabel = new JLabel(new ImageIcon(scaledImage)); // 创建图片标签
        imageLabel.setHorizontalAlignment(JLabel.CENTER); // 设置水平居中
        imageLabel.setVerticalAlignment(JLabel.CENTER); // 设置垂直居中
        imagePanel.add(imageLabel, BorderLayout.CENTER); // 将图片标签添加到图片面板中央
        mainPanel.add(imagePanel, BorderLayout.WEST); // 将图片面板添加到主面板左侧

        // 创建右侧商品信息面板
        JPanel infoPanel = new JPanel(); // 创建信息面板
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS)); // 设置垂直盒子布局
        infoPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0)); // 设置左边距为20

        // 添加商品ID
        JLabel idLabel = new JLabel("商品ID: " + product.getId()); // 创建商品ID标签
        idLabel.setFont(new Font("宋体", Font.PLAIN, 16)); // 设置字体为宋体16号
        idLabel.setAlignmentX(Component.LEFT_ALIGNMENT); // 设置左对齐

        // 添加商品名称
        JLabel nameLabel = new JLabel(product.getName()); // 创建商品名称标签
        nameLabel.setFont(new Font("宋体", Font.BOLD, 24)); // 设置字体为宋体粗体24号
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT); // 设置左对齐

        // 添加商品价格
        JLabel priceLabel = new JLabel("价格: ¥" + product.getPrice()); // 创建价格标签
        priceLabel.setFont(new Font("宋体", Font.PLAIN, 20)); // 设置字体为宋体20号
        priceLabel.setForeground(Color.RED); // 设置字体颜色为红色
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT); // 设置左对齐

        // 添加商品库存
        JLabel stockLabel = new JLabel("库存: " + product.getStock()); // 创建库存标签
        stockLabel.setFont(new Font("宋体", Font.PLAIN, 16)); // 设置字体为宋体16号
        stockLabel.setAlignmentX(Component.LEFT_ALIGNMENT); // 设置左对齐

        // 添加商品标签
        JLabel tagsLabel = new JLabel(); // 创建标签标签
        if (product.getTags() != null && !product.getTags().isEmpty()) { // 判断标签是否存在
            tagsLabel.setText("标签: " + product.getTags()); // 设置标签文本
        } else {
            tagsLabel.setText("标签: 无"); // 设置默认文本
        }
        tagsLabel.setFont(new Font("宋体", Font.PLAIN, 16)); // 设置字体为宋体16号
        tagsLabel.setAlignmentX(Component.LEFT_ALIGNMENT); // 设置左对齐

        // 添加好评率
        double positiveRate = reviewService.getPositiveRate(product.getId());
        int reviewCount = reviewService.getReviewCount(product.getId());
        JLabel ratingLabel = new JLabel(); // 创建好评率标签
        if (reviewCount > 0) {
            ratingLabel.setText(String.format("好评率: %.1f%% (%d条评价)", positiveRate, reviewCount));
            if (positiveRate >= 80) {
                ratingLabel.setForeground(new Color(39, 174, 96)); // 绿色
            } else if (positiveRate >= 60) {
                ratingLabel.setForeground(new Color(230, 126, 34)); // 橙色
            } else {
                ratingLabel.setForeground(new Color(192, 57, 43)); // 红色
            }
        } else {
            ratingLabel.setText("好评率: 暂无评价");
            ratingLabel.setForeground(new Color(149, 165, 166)); // 灰色
        }
        ratingLabel.setFont(new Font("宋体", Font.PLAIN, 16)); // 设置字体
        ratingLabel.setAlignmentX(Component.LEFT_ALIGNMENT); // 设置左对齐

        // 创建优惠券领取按钮
        JButton couponButton = new JButton();
        couponButton.setFont(new Font("宋体", Font.PLAIN, 14));
        couponButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 查询该商品的专属优惠券和卖家的全场优惠券
        List<Coupon> allCoupons = couponService.getValidCouponsBySellerId(product.getSellerId());

        // 优先找商品专属优惠券，然后找全场优惠券
        Coupon availableCoupon = null;
        for (Coupon coupon : allCoupons) {
            if (coupon.getProductId() == product.getId()) {
                availableCoupon = coupon;
                break;
            }
        }
        // 如果没有商品专属优惠券，使用全场优惠券
        if (availableCoupon == null && !allCoupons.isEmpty()) {
            availableCoupon = allCoupons.get(0);
        }

        if (availableCoupon != null) {
            String couponText;
            if ("discount".equals(availableCoupon.getType())) {
                couponText = String.format("领取 %.0f折优惠券", availableCoupon.getDiscount() * 10);
            } else {
                couponText = String.format("领取 %s元优惠券", availableCoupon.getCashAmount());
            }

            final int couponId = availableCoupon.getId();

            // 检查用户是否已领取
            if (currentUser != null && userCouponService.hasUserReceivedCoupon(currentUser.getId(), couponId)) {
                couponButton.setText("已领取");
                couponButton.setBackground(new Color(200, 200, 200));
                couponButton.setForeground(Color.GRAY);
                couponButton.setEnabled(false);
            } else {
                couponButton.setText(couponText);
                couponButton.setBackground(new Color(243, 156, 18)); // 橙色
                couponButton.setForeground(Color.WHITE);
                couponButton.addActionListener(e -> receiveCoupon(couponId));
            }
        } else {
            couponButton.setText("暂无优惠券");
            couponButton.setBackground(new Color(200, 200, 200));
            couponButton.setForeground(Color.GRAY);
            couponButton.setEnabled(false);
        }

        // 添加组件到信息面板
        infoPanel.add(idLabel); // 添加商品ID标签
        infoPanel.add(Box.createVerticalStrut(10)); // 添加10像素垂直间距
        infoPanel.add(nameLabel); // 添加商品名称标签
        infoPanel.add(Box.createVerticalStrut(15)); // 添加15像素垂直间距
        infoPanel.add(priceLabel); // 添加价格标签
        infoPanel.add(Box.createVerticalStrut(10)); // 添加10像素垂直间距
        infoPanel.add(stockLabel); // 添加库存标签
        infoPanel.add(Box.createVerticalStrut(10)); // 添加10像素垂直间距
        infoPanel.add(tagsLabel); // 添加标签标签
        infoPanel.add(Box.createVerticalStrut(10)); // 添加10像素垂直间距
        infoPanel.add(ratingLabel); // 添加好评率标签
        infoPanel.add(Box.createVerticalStrut(10)); // 添加10像素垂直间距
        infoPanel.add(couponButton); // 添加优惠券按钮
        mainPanel.add(infoPanel, BorderLayout.CENTER); // 将信息面板添加到主面板中央
        topPanel.add(mainPanel); // 将主面板添加到顶部面板
        add(topPanel, BorderLayout.NORTH); // 将顶部面板添加到对话框北部

        // 创建商品详情表格面板
        JPanel tablePanel = new JPanel();
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // 创建表格数据
        String[] columnNames = { "属性", "值" };
        Object[][] data = {
                { "商品ID", product.getId() },
                { "商品名称", product.getName() },
                { "价格", "¥" + product.getPrice() },
                { "库存", product.getStock() },
                { "标签", (product.getTags() != null && !product.getTags().isEmpty()) ? product.getTags() : "无" },
                { "分类", (product.getCategory() != null && !product.getCategory().isEmpty()) ? product.getCategory()
                        : "未分类" },
                { "状态", "上架".equals(product.getStatus()) ? "上架中" : "已下架" },
                { "卖家ID", product.getSellerId() }
        };

        // 创建表格
        JTable infoTable = new JTable(data, columnNames);
        infoTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        infoTable.setRowHeight(30);
        infoTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        infoTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        infoTable.setEnabled(false); // 设为不可编辑

        // 设置表格样式
        infoTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));
        infoTable.getTableHeader().setBackground(new Color(59, 130, 246));
        infoTable.getTableHeader().setForeground(Color.WHITE);
        infoTable.setBackground(Color.WHITE);
        infoTable.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // 创建滚动面板
        JScrollPane tableScrollPane = new JScrollPane(infoTable);
        tableScrollPane.setPreferredSize(new Dimension(750, 220));
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        add(tablePanel, BorderLayout.CENTER);

        // 创建优惠券领取面板（仅买家可见）
        if (currentUser == null || !"seller".equals(currentUser.getRole())) {
            createCouponPanel();
        }

        // 创建商品描述面板
        JPanel descPanel = new JPanel(); // 创建描述面板
        descPanel.setLayout(new BorderLayout()); // 设置边框布局
        descPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20)); // 设置边距

        // 添加描述标题
        JLabel descTitleLabel = new JLabel("商品描述:"); // 创建描述标题标签
        descTitleLabel.setFont(new Font("宋体", Font.BOLD, 16)); // 设置字体为宋体粗体16号
        descPanel.add(descTitleLabel, BorderLayout.NORTH); // 将标题添加到描述面板北部

        // 处理商品描述，移除.png后缀
        String desc = product.getDescription(); // 获取商品描述
        if (desc.endsWith(".png")) { // 判断是否以.png结尾
            desc = desc.substring(0, desc.length() - 4); // 移除.png后缀
        }
        // 创建描述文本区域
        JTextArea descTextArea = new JTextArea(desc); // 创建文本区域
        descTextArea.setEditable(false); // 设置为不可编辑
        descTextArea.setLineWrap(true); // 设置自动换行
        descTextArea.setWrapStyleWord(true); // 设置按单词换行
        descTextArea.setFont(new Font("宋体", Font.PLAIN, 16)); // 设置字体为宋体16号
        // 创建滚动面板
        JScrollPane descScrollPane = new JScrollPane(descTextArea); // 创建滚动面板
        descScrollPane.setPreferredSize(new Dimension(750, 200)); // 设置滚动面板大小
        descPanel.add(descScrollPane, BorderLayout.CENTER); // 将滚动面板添加到描述面板中央
        add(descPanel, BorderLayout.CENTER); // 将描述面板添加到对话框中央

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel(); // 创建按钮面板
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0)); // 设置流式布局，居中对齐
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0)); // 设置底部边距

        // 如果是买家，显示购买相关按钮
        if (currentUser == null || !"seller".equals(currentUser.getRole())) { // 判断是否为买家
            // 创建数量选择面板
            JPanel quantityPanel = new JPanel(); // 创建数量选择面板
            quantityPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0)); // 设置流式布局
            JLabel quantityLabel = new JLabel("数量:"); // 创建数量标签
            quantityLabel.setFont(new Font("宋体", Font.PLAIN, 14)); // 设置字体为宋体14号
            // 创建数量选择器，范围1到商品库存
            JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, product.getStock(), 1));
            quantitySpinner.setPreferredSize(new Dimension(60, 25)); // 设置选择器大小
            quantityPanel.add(quantityLabel); // 添加数量标签
            quantityPanel.add(quantitySpinner); // 添加数量选择器
            buttonPanel.add(quantityPanel); // 添加数量面板到按钮面板

            // 创建加入购物车按钮
            JButton addToCartButton = new JButton("加入购物车"); // 创建按钮
            ButtonStyle.setPrimaryStyle(addToCartButton); // 设置按钮样式
            addToCartButton.setPreferredSize(new Dimension(120, 36)); // 设置按钮大小
            addToCartButton.addActionListener(e -> { // 添加点击事件监听器
                if (currentUser == null || currentUser.getId() == 0 || "guest".equals(currentUser.getUsername())) { // 判断是否为访客
                    JOptionPane.showMessageDialog(this, "请先登录"); // 提示用户登录
                    return;
                }
                int quantity = (int) quantitySpinner.getValue(); // 获取选择的数量
                cartService.addToCart(currentUser.getId(), product.getId(), quantity); // 添加到购物车
                JOptionPane.showMessageDialog(this, "已成功加入购物车！"); // 显示成功提示
            });
            buttonPanel.add(addToCartButton); // 添加按钮到按钮面板

            // 创建直接购买按钮
            JButton buyNowButton = new JButton("直接购买"); // 创建按钮
            ButtonStyle.setSuccessStyle(buyNowButton); // 设置按钮样式
            buyNowButton.setPreferredSize(new Dimension(120, 36)); // 设置按钮大小
            buyNowButton.addActionListener(e -> { // 添加点击事件监听器
                if (currentUser == null || currentUser.getId() == 0 || "guest".equals(currentUser.getUsername())) { // 判断是否为访客
                    JOptionPane.showMessageDialog(this, "请先登录"); // 提示用户登录
                    return;
                }
                int quantity = (int) quantitySpinner.getValue(); // 获取选择的数量
                // 显示订单确认对话框
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this); // 获取父窗口
                OrderConfirmDialog confirmDialog = new OrderConfirmDialog(parentFrame, currentUser, product,
                        quantity);
                confirmDialog.setVisible(true); // 显示订单确认对话框
                if (confirmDialog.isConfirmed()) { // 判断用户是否确认订单
                    dispose(); // 关闭商品详情对话框
                }
            });
            buttonPanel.add(buyNowButton); // 添加按钮到按钮面板

            // 创建收藏按钮
            favoriteButton = new JButton(); // 创建收藏按钮
            updateFavoriteButton(); // 更新按钮状态
            favoriteButton.setPreferredSize(new Dimension(100, 36)); // 设置按钮大小
            favoriteButton.addActionListener(e -> { // 添加点击事件监听器
                if (currentUser == null || currentUser.getId() == 0 || "guest".equals(currentUser.getUsername())) { // 判断是否为访客
                    JOptionPane.showMessageDialog(this, "请先登录"); // 提示用户登录
                    return;
                }
                boolean isFavorited = favoriteService.isFavorited(currentUser.getId(), product.getId()); // 获取当前收藏状态
                if (isFavorited) {
                    favoriteService.removeFavorite(currentUser.getId(), product.getId()); // 取消收藏
                    JOptionPane.showMessageDialog(this, "已取消收藏"); // 显示提示
                } else {
                    favoriteService.addFavorite(currentUser.getId(), product.getId()); // 添加收藏
                    JOptionPane.showMessageDialog(this, "收藏成功！"); // 显示提示
                }
                updateFavoriteButton(); // 更新按钮状态
            });
            buttonPanel.add(favoriteButton); // 添加按钮到按钮面板
        }

        // 如果是卖家，显示商品管理和优惠券管理按钮
        if (currentUser != null && "seller".equals(currentUser.getRole())) { // 判断是否为卖家
            JButton editProductButton = new JButton("修改商品"); // 创建修改商品按钮
            ButtonStyle.setPrimaryStyle(editProductButton); // 设置按钮样式
            editProductButton.addActionListener(e -> showEditProductDialog()); // 添加点击事件
            buttonPanel.add(editProductButton); // 添加按钮到按钮面板

            JButton manageCouponButton = new JButton("管理优惠券"); // 创建管理优惠券按钮
            ButtonStyle.setSuccessStyle(manageCouponButton); // 设置按钮样式
            manageCouponButton.addActionListener(e -> showCouponManagementDialog()); // 添加点击事件
            buttonPanel.add(manageCouponButton); // 添加按钮到按钮面板
        }

        // 创建查看评论按钮（所有用户都显示）
        JButton viewReviewsButton = new JButton("查看评论"); // 创建查看评论按钮
        ButtonStyle.setWarningStyle(viewReviewsButton); // 设置按钮样式
        viewReviewsButton.setPreferredSize(new Dimension(100, 36)); // 设置按钮大小
        viewReviewsButton.addActionListener(e -> showReviewsDialog()); // 添加点击事件
        buttonPanel.add(viewReviewsButton); // 添加按钮到按钮面板

        // 创建关闭按钮（所有用户都显示）
        JButton closeButton = new JButton("关闭"); // 创建关闭按钮
        ButtonStyle.setDefaultStyle(closeButton); // 设置按钮样式
        closeButton.setPreferredSize(new Dimension(100, 36)); // 设置按钮大小
        closeButton.addActionListener(e -> dispose()); // 添加关闭对话框事件
        buttonPanel.add(closeButton); // 添加按钮到按钮面板

        add(buttonPanel, BorderLayout.SOUTH); // 将按钮面板添加到对话框南部

        // 设置默认关闭操作
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // 添加窗口关闭监听器，确保关闭时不会触发任何额外的页面切换逻辑
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                // 直接关闭对话框，不执行任何额外操作
                dispose();
            }
        });
    }

    /**
     * 创建优惠券领取面板
     */
    private void createCouponPanel() {
        // 获取商品专属优惠券
        List<Coupon> coupons = couponService.getProductCoupons(product.getId());

        if (coupons == null || coupons.isEmpty()) {
            return; // 如果没有优惠券，不显示面板
        }

        JPanel couponPanel = new JPanel();
        couponPanel.setLayout(new BorderLayout());
        couponPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // 添加标题
        JLabel titleLabel = new JLabel("优惠券");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setForeground(new Color(220, 53, 69));
        couponPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建优惠券列表面板
        JPanel couponListPanel = new JPanel();
        couponListPanel.setLayout(new BoxLayout(couponListPanel, BoxLayout.Y_AXIS));

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        for (Coupon coupon : coupons) {
            JPanel couponCard = new JPanel();
            couponCard.setLayout(new BorderLayout(10, 0));
            couponCard.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
            couponCard.setBackground(Color.WHITE);
            couponCard.setPreferredSize(new Dimension(750, 60));

            // 左侧金额区域
            JPanel leftPanel = new JPanel();
            leftPanel.setLayout(new BorderLayout());
            leftPanel.setBackground(new Color(220, 53, 69));
            leftPanel.setPreferredSize(new Dimension(100, 60));

            JLabel amountLabel;
            if ("discount".equals(coupon.getType())) {
                amountLabel = new JLabel((int) (coupon.getDiscount() * 10) + "折");
            } else {
                amountLabel = new JLabel("¥" + coupon.getCashAmount());
            }
            amountLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
            amountLabel.setForeground(Color.WHITE);
            amountLabel.setHorizontalAlignment(SwingConstants.CENTER);
            leftPanel.add(amountLabel, BorderLayout.CENTER);

            // 右侧信息区域
            JPanel rightPanel = new JPanel();
            rightPanel.setLayout(new BorderLayout());

            JPanel infoTopPanel = new JPanel();
            infoTopPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

            JLabel nameLabel = new JLabel(coupon.getName());
            nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            nameLabel.setForeground(Color.BLACK);
            infoTopPanel.add(nameLabel);

            JLabel conditionLabel = new JLabel("满" + coupon.getMinAmount() + "元可用");
            conditionLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            conditionLabel.setForeground(Color.GRAY);
            infoTopPanel.add(conditionLabel);

            rightPanel.add(infoTopPanel, BorderLayout.NORTH);

            JLabel dateLabel = new JLabel(
                    "有效期: " + sdf.format(coupon.getStartTime()) + " - " + sdf.format(coupon.getEndTime()));
            dateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            dateLabel.setForeground(Color.GRAY);
            rightPanel.add(dateLabel, BorderLayout.CENTER);

            // 领取按钮
            JButton receiveButton = new JButton("领取");
            ButtonStyle.setPrimaryStyle(receiveButton);
            receiveButton.setPreferredSize(new Dimension(80, 30));
            receiveButton.addActionListener(e -> receiveCoupon(coupon));

            couponCard.add(leftPanel, BorderLayout.WEST);
            couponCard.add(rightPanel, BorderLayout.CENTER);
            couponCard.add(receiveButton, BorderLayout.EAST);

            couponListPanel.add(couponCard);
            couponListPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(couponListPanel);
        scrollPane.setBorder(null);
        scrollPane.setPreferredSize(new Dimension(750, Math.min(coupons.size() * 70 + 20, 200)));
        couponPanel.add(scrollPane, BorderLayout.CENTER);

        add(couponPanel, BorderLayout.CENTER);
    }

    /**
     * 领取优惠券
     */
    private void receiveCoupon(Coupon coupon) {
        if (currentUser == null || currentUser.getId() == 0 || "guest".equals(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }

        boolean success = userCouponService.receiveCoupon(currentUser.getId(), coupon.getId());

        if (success) {
            JOptionPane.showMessageDialog(this, "领取成功！");
            // 刷新优惠券面板
            createCouponPanel();
        } else {
            JOptionPane.showMessageDialog(this, "领取失败，可能已领取过该优惠券或优惠券已领完");
        }
    }

    private void receiveCoupon(int couponId) {
        if (currentUser == null || currentUser.getId() == 0 || "guest".equals(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }

        Coupon coupon = couponService.getCouponById(couponId);
        if (coupon == null) {
            JOptionPane.showMessageDialog(this, "优惠券不存在");
            return;
        }

        boolean success = userCouponService.receiveCoupon(currentUser.getId(), couponId);

        if (success) {
            JOptionPane.showMessageDialog(this, "领取成功！");
            // 刷新对话框
            this.dispose();
            new ProductDetailDialog(null, product, currentUser).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "领取失败，可能已领取过该优惠券或优惠券已领完");
        }
    }

    /**
     * 显示修改商品对话框（使用和添加商品一样的界面）
     */
    private void showEditProductDialog() {
        // 创建主对话框
        JDialog editDialog = new JDialog(this, "修改商品", true);
        editDialog.setSize(500, 800); // 设置尺寸
        editDialog.setLocationRelativeTo(this); // 居中显示
        editDialog.setLayout(new BorderLayout()); // 设置布局
        editDialog.getContentPane().setBackground(new Color(245, 245, 245)); // 设置背景色

        // 顶部标题栏
        JPanel headerPanel = new JPanel(new BorderLayout()); // 创建标题面板
        headerPanel.setBackground(new Color(59, 130, 246)); // 设置蓝色背景
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25)); // 设置边距

        JLabel titleLabel = new JLabel("编辑商品"); // 创建标题标签
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20)); // 设置字体
        titleLabel.setForeground(Color.WHITE); // 设置白色文字
        headerPanel.add(titleLabel, BorderLayout.WEST); // 添加到左侧
        editDialog.add(headerPanel, BorderLayout.NORTH); // 添加到顶部

        // 表单内容面板
        JPanel formPanel = new JPanel(); // 创建表单面板
        formPanel.setLayout(new GridBagLayout()); // 设置网格布局
        formPanel.setBackground(Color.WHITE); // 设置白色背景
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1), // 灰色外边框
                BorderFactory.createEmptyBorder(25, 25, 20, 25))); // 内边距

        // 网格布局约束
        GridBagConstraints gbc = new GridBagConstraints(); // 创建约束对象
        gbc.insets = new Insets(12, 10, 12, 10); // 设置间距
        gbc.anchor = GridBagConstraints.WEST; // 左对齐
        gbc.fill = GridBagConstraints.HORIZONTAL; // 水平填充
        gbc.weightx = 1.0; // 水平权重

        // 商品图片上传
        gbc.gridx = 0; // 第0列
        gbc.gridy = 0; // 第0行
        gbc.gridwidth = 1; // 跨1列
        gbc.weightx = 0; // 不拉伸
        JLabel imageLabel = new JLabel("商品图片"); // 创建标签
        imageLabel.setFont(new Font("微软雅黑", Font.BOLD, 14)); // 设置字体
        imageLabel.setForeground(new Color(37, 41, 51)); // 设置深色
        formPanel.add(imageLabel, gbc); // 添加到表单

        gbc.gridx = 1; // 第1列
        gbc.weightx = 1.0; // 水平拉伸
        JPanel imagePanel = new JPanel(new BorderLayout()); // 创建图片面板
        imagePanel.setBackground(Color.WHITE); // 设置白色背景

        // 图片预览标签
        JLabel previewLabel = new JLabel("点击上传图片"); // 创建预览标签
        previewLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12)); // 设置字体
        previewLabel.setForeground(new Color(156, 163, 175)); // 设置灰色
        previewLabel.setHorizontalAlignment(JLabel.CENTER); // 水平居中
        previewLabel.setVerticalAlignment(JLabel.CENTER); // 垂直居中
        // 设置边框样式
        previewLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true), // 虚线边框
                BorderFactory.createEmptyBorder(40, 40, 40, 40))); // 内边距

        // 如果已有图片，显示图片预览
        String existingImagePath = product.getImage();
        if (existingImagePath != null && !existingImagePath.isEmpty()) {
            File imageFile = new File(existingImagePath);
            if (imageFile.exists()) {
                ImageIcon icon = new ImageIcon(existingImagePath);
                Image scaledImage = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                previewLabel.setIcon(new ImageIcon(scaledImage));
                previewLabel.setText("");
            }
        }

        JButton uploadButton = new JButton("上传图片"); // 创建上传按钮
        ButtonStyle.setDefaultStyle(uploadButton); // 设置默认样式
        ButtonStyle.setSmallButton(uploadButton); // 设置小尺寸

        imagePanel.add(previewLabel, BorderLayout.CENTER); // 添加预览标签
        imagePanel.add(uploadButton, BorderLayout.SOUTH); // 添加上传按钮
        formPanel.add(imagePanel, gbc); // 添加到表单

        // 存储选中的图片文件路径
        String[] selectedImagePath = { null };

        // 上传按钮点击事件
        uploadButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser(); // 创建文件选择器
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "图片文件", "jpg", "jpeg", "png", "gif"));

            int result = fileChooser.showOpenDialog(editDialog); // 显示选择对话框
            if (result == JFileChooser.APPROVE_OPTION) { // 如果选择了文件
                File selectedFile = fileChooser.getSelectedFile(); // 获取选中的文件
                selectedImagePath[0] = selectedFile.getAbsolutePath(); // 保存文件路径

                // 显示图片预览
                ImageIcon icon = new ImageIcon(selectedFile.getAbsolutePath()); // 加载图片
                Image scaledImage = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH); // 缩放
                previewLabel.setIcon(new ImageIcon(scaledImage)); // 设置图标
                previewLabel.setText(""); // 清除文字
            }
        });

        // 商品名称输入
        gbc.gridx = 0; // 第0列
        gbc.gridy = 1; // 第1行
        gbc.gridwidth = 1; // 跨1列
        gbc.weightx = 0; // 不拉伸
        JLabel nameLabel = new JLabel("商品名称"); // 创建标签
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14)); // 设置字体
        nameLabel.setForeground(new Color(37, 41, 51)); // 设置深色
        formPanel.add(nameLabel, gbc); // 添加到表单

        gbc.gridx = 1; // 第1列
        gbc.weightx = 1.0; // 水平拉伸
        JTextField nameField = new JTextField(product.getName(), 25); // 创建输入框，预填充现有值
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 14)); // 设置字体
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true), // 虚线边框
                BorderFactory.createEmptyBorder(10, 12, 10, 12))); // 内边距
        nameField.setBackground(Color.WHITE); // 设置白色背景
        formPanel.add(nameField, gbc); // 添加到表单

        // 商品描述输入
        gbc.gridx = 0; // 第0列
        gbc.gridy = 2; // 第2行
        gbc.weightx = 0; // 不拉伸
        JLabel descLabel = new JLabel("商品描述"); // 创建标签
        descLabel.setFont(new Font("微软雅黑", Font.BOLD, 14)); // 设置字体
        descLabel.setForeground(new Color(37, 41, 51)); // 设置深色
        formPanel.add(descLabel, gbc); // 添加到表单

        gbc.gridx = 1; // 第1列
        gbc.weightx = 1.0; // 水平拉伸
        JTextField descField = new JTextField(product.getDescription(), 25); // 创建输入框，预填充现有值
        descField.setFont(new Font("微软雅黑", Font.PLAIN, 14)); // 设置字体
        descField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true), // 虚线边框
                BorderFactory.createEmptyBorder(10, 12, 10, 12))); // 内边距
        formPanel.add(descField, gbc); // 添加到表单

        // 商品价格输入
        gbc.gridx = 0; // 第0列
        gbc.gridy = 3; // 第3行
        gbc.weightx = 0; // 不拉伸
        JLabel priceLabel = new JLabel("商品价格"); // 创建标签
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 14)); // 设置字体
        priceLabel.setForeground(new Color(37, 41, 51)); // 设置深色
        formPanel.add(priceLabel, gbc); // 添加到表单

        gbc.gridx = 1; // 第1列
        gbc.weightx = 1.0; // 水平拉伸
        JPanel priceInputPanel = new JPanel(new BorderLayout()); // 创建价格输入面板
        priceInputPanel.setBackground(Color.WHITE); // 设置白色背景
        JLabel pricePrefix = new JLabel("¥"); // 创建人民币符号
        pricePrefix.setFont(new Font("微软雅黑", Font.PLAIN, 14)); // 设置字体
        pricePrefix.setForeground(new Color(107, 114, 128)); // 设置灰色
        pricePrefix.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 0)); // 设置边距
        priceInputPanel.add(pricePrefix, BorderLayout.WEST); // 添加到左侧

        JTextField priceField = new JTextField(String.valueOf(product.getPrice()), 20); // 创建价格输入框，预填充现有值
        priceField.setFont(new Font("微软雅黑", Font.PLAIN, 14)); // 设置字体
        priceField.setBorder(null); // 无边框
        priceField.setBackground(Color.WHITE); // 设置白色背景
        priceInputPanel.add(priceField, BorderLayout.CENTER); // 添加到中央

        priceInputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true), // 虚线边框
                BorderFactory.createEmptyBorder(0, 0, 0, 12))); // 右边距
        formPanel.add(priceInputPanel, gbc); // 添加到表单

        // 商品库存输入
        gbc.gridx = 0; // 第0列
        gbc.gridy = 4; // 第4行
        gbc.weightx = 0; // 不拉伸
        JLabel stockLabel = new JLabel("商品库存"); // 创建标签
        stockLabel.setFont(new Font("微软雅黑", Font.BOLD, 14)); // 设置字体
        stockLabel.setForeground(new Color(37, 41, 51)); // 设置深色
        formPanel.add(stockLabel, gbc); // 添加到表单

        gbc.gridx = 1; // 第1列
        gbc.weightx = 1.0; // 水平拉伸
        JTextField stockField = new JTextField(String.valueOf(product.getStock()), 25); // 创建输入框，预填充现有值
        stockField.setFont(new Font("微软雅黑", Font.PLAIN, 14)); // 设置字体
        stockField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true), // 虚线边框
                BorderFactory.createEmptyBorder(10, 12, 10, 12))); // 内边距
        formPanel.add(stockField, gbc); // 添加到表单

        // 商品标签选择
        gbc.gridx = 0; // 第0列
        gbc.gridy = 5; // 第5行
        gbc.weightx = 0; // 不拉伸
        JLabel tagsLabel = new JLabel("商品标签"); // 创建标签
        tagsLabel.setFont(new Font("微软雅黑", Font.BOLD, 14)); // 设置字体
        tagsLabel.setForeground(new Color(37, 41, 51)); // 设置深色
        formPanel.add(tagsLabel, gbc); // 添加到表单

        gbc.gridx = 1; // 第1列
        gbc.weightx = 1.0; // 水平拉伸
        JComboBox<String> tagsComboBox = new JComboBox<>(new String[] { "学生用品", "收纳", "展示", "定制" });
        tagsComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 14)); // 设置字体
        tagsComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true), // 虚线边框
                BorderFactory.createEmptyBorder(8, 10, 8, 10))); // 内边距
        tagsComboBox.setBackground(Color.WHITE); // 设置白色背景
        // 设置选中的标签
        String currentTags = product.getTags();
        if (currentTags != null && !currentTags.isEmpty()) {
            tagsComboBox.setSelectedItem(currentTags);
        }
        formPanel.add(tagsComboBox, gbc); // 添加到表单

        editDialog.add(formPanel, BorderLayout.CENTER); // 添加表单到对话框中央

        // 底部按钮面板
        JPanel buttonPanel = new JPanel(); // 创建按钮面板
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 0)); // 设置右对齐布局
        buttonPanel.setBackground(new Color(245, 245, 245)); // 设置背景色
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 20, 25)); // 设置边距

        JButton cancelButton = new JButton("取消"); // 创建取消按钮
        ButtonStyle.setDefaultStyle(cancelButton); // 设置默认样式
        ButtonStyle.setMediumButton(cancelButton); // 设置中等尺寸
        cancelButton.addActionListener(e -> editDialog.dispose()); // 关闭对话框
        buttonPanel.add(cancelButton); // 添加到面板

        JButton saveButton = new JButton("更新商品"); // 创建保存按钮
        ButtonStyle.setSuccessStyle(saveButton); // 设置成功样式
        ButtonStyle.setMediumButton(saveButton); // 设置中等尺寸
        saveButton.addActionListener(e -> {
            try {
                // 获取表单数据
                String name = nameField.getText().trim(); // 获取商品名称
                String description = descField.getText().trim(); // 获取商品描述
                double price = Double.parseDouble(priceField.getText().trim()); // 获取价格
                int stock = Integer.parseInt(stockField.getText().trim()); // 获取库存
                String tags = (String) tagsComboBox.getSelectedItem(); // 获取标签

                // 表单验证
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog, "请输入商品名称");
                    nameField.requestFocus();
                    return;
                }
                if (description.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog, "请输入商品描述");
                    descField.requestFocus();
                    return;
                }
                if (price <= 0) {
                    JOptionPane.showMessageDialog(editDialog, "价格必须大于0");
                    priceField.requestFocus();
                    return;
                }
                if (stock < 0) {
                    JOptionPane.showMessageDialog(editDialog, "库存不能为负数");
                    stockField.requestFocus();
                    return;
                }

                // 更新商品对象
                product.setName(name);
                product.setDescription(description);
                product.setPrice(price);
                product.setStock(stock);
                product.setTags(tags);
                product.setCategory(tags);

                // 如果选择了新图片，处理并保存
                if (selectedImagePath[0] != null) {
                    // 处理图片上传（转换为PNG格式）
                    String imagePath = saveProductImage(selectedImagePath[0], product.getSellerId(), tags,
                            product.getId());
                    product.setImage(imagePath);
                }

                productService.updateProduct(product); // 更新商品

                editDialog.dispose(); // 关闭对话框
                this.dispose(); // 关闭商品详情对话框

                JOptionPane.showMessageDialog(this, "商品更新成功"); // 显示成功提示
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editDialog, "请输入正确的数字格式");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(editDialog, "更新商品失败: " + ex.getMessage());
            }
        });
        buttonPanel.add(saveButton); // 添加保存按钮

        editDialog.add(buttonPanel, BorderLayout.SOUTH); // 添加按钮面板到底部

        editDialog.setVisible(true); // 显示对话框
    }

    /**
     * 保存商品图片到指定目录，并转换为PNG格式
     */
    private String saveProductImage(String sourcePath, int sellerId, String category, int productId) {
        try {
            File sourceFile = new File(sourcePath);
            if (!sourceFile.exists()) {
                return null;
            }

            // 确保目录存在
            String dirPath = "img/goods/" + sellerId + "/" + category;
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 加载源图片
            ImageIcon icon = new ImageIcon(sourcePath);
            int width = icon.getIconWidth();
            int height = icon.getIconHeight();

            // 创建PNG图片
            BufferedImage pngImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = pngImage.createGraphics();
            g2d.drawImage(icon.getImage(), 0, 0, null);
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.dispose();

            // 保存为PNG格式
            String targetPath = dirPath + "/" + productId + ".png";
            javax.imageio.ImageIO.write(pngImage, "PNG", new File(targetPath));

            return targetPath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 显示优惠券管理对话框
     */
    private void showCouponManagementDialog() {
        // 创建优惠券管理对话框，模态对话框
        JDialog couponDialog = new JDialog(this, "优惠券管理", true);
        couponDialog.setSize(700, 500); // 设置对话框大小为700x500
        couponDialog.setLocationRelativeTo(this); // 居中显示在当前对话框上
        couponDialog.setLayout(new BorderLayout()); // 设置边框布局

        // 按钮面板
        JPanel buttonPanel = new JPanel(); // 创建按钮面板
        JButton addDiscountButton = new JButton("添加打折券"); // 创建添加打折券按钮
        addDiscountButton.addActionListener(e -> showAddCouponDialog("discount")); // 添加点击事件
        buttonPanel.add(addDiscountButton); // 添加按钮

        JButton addCashButton = new JButton("添加现金券"); // 创建添加现金券按钮
        addCashButton.addActionListener(e -> showAddCouponDialog("cash")); // 添加点击事件
        buttonPanel.add(addCashButton); // 添加按钮

        couponDialog.add(buttonPanel, BorderLayout.NORTH); // 将按钮面板添加到北部

        // 优惠券列表
        List<Coupon> coupons = couponService.getCouponsBySellerId(currentUser.getId()); // 获取当前卖家的优惠券列表
        // 定义表格列名
        String[] columnNames = { "ID", "名称", "类型", "折扣/金额", "最低消费", "数量", "剩余", "状态", "有效期", "操作" };
        Object[][] data = new Object[coupons.size()][10]; // 创建数据数组

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // 创建日期格式化器

        // 遍历优惠券列表，填充数据
        for (int i = 0; i < coupons.size(); i++) {
            Coupon c = coupons.get(i); // 获取当前优惠券
            data[i][0] = c.getId(); // 设置优惠券ID
            data[i][1] = c.getName(); // 设置优惠券名称
            data[i][2] = "discount".equals(c.getType()) ? "打折券" : "现金券"; // 设置优惠券类型
            // 设置折扣或金额
            data[i][3] = "discount".equals(c.getType()) ? (int) (c.getDiscount() * 10) + "折" : "¥" + c.getCashAmount();
            data[i][4] = "¥" + c.getMinAmount(); // 设置最低消费
            data[i][5] = c.getQuantity(); // 设置发放数量
            data[i][6] = c.getRemainingQuantity(); // 设置剩余数量
            data[i][7] = c.isValid() ? "可用" : "不可用"; // 设置状态
            data[i][8] = sdf.format(c.getStartTime()) + " - " + sdf.format(c.getEndTime()); // 设置有效期
            data[i][9] = "删除"; // 设置操作列
        }

        JTable table = new JTable(data, columnNames); // 创建表格
        // 添加鼠标点击事件监听器
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.rowAtPoint(evt.getPoint()); // 获取点击的行
                int col = table.columnAtPoint(evt.getPoint()); // 获取点击的列
                if (col == 9 && row < coupons.size()) { // 判断是否点击了操作列
                    int couponId = coupons.get(row).getId(); // 获取优惠券ID
                    // 显示确认删除对话框
                    if (JOptionPane.showConfirmDialog(couponDialog, "确定删除此优惠券？", "确认删除",
                            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        couponService.deleteCoupon(couponId); // 删除优惠券
                        JOptionPane.showMessageDialog(couponDialog, "删除成功"); // 显示成功提示
                        couponDialog.dispose(); // 关闭对话框
                        showCouponManagementDialog(); // 重新显示对话框（刷新列表）
                    }
                }
            }
        });

        couponDialog.add(new JScrollPane(table), BorderLayout.CENTER); // 将表格添加到滚动面板并放入中央
        couponDialog.setVisible(true); // 显示对话框
    }

    /**
     * 显示添加优惠券对话框
     * 
     * @param type 优惠券类型，"discount"表示打折券，"cash"表示现金券
     */
    private void showAddCouponDialog(String type) {
        // 创建添加优惠券对话框，根据类型设置标题
        JDialog addDialog = new JDialog(this, type.equals("discount") ? "添加打折券" : "添加现金券", true);
        addDialog.setSize(400, 400); // 设置对话框大小为400x400
        addDialog.setLocationRelativeTo(this); // 居中显示在当前对话框上
        addDialog.setLayout(new BorderLayout()); // 设置边框布局

        // 创建内容面板
        JPanel contentPanel = new JPanel(); // 创建内容面板
        contentPanel.setLayout(new GridBagLayout()); // 设置网格包布局
        GridBagConstraints gbc = new GridBagConstraints(); // 创建网格约束对象
        gbc.insets = new Insets(5, 5, 5, 5); // 设置组件间距
        gbc.anchor = GridBagConstraints.WEST; // 设置组件左对齐

        // 优惠券名称输入框
        gbc.gridx = 0; // 设置列索引为0
        gbc.gridy = 0; // 设置行索引为0
        contentPanel.add(new JLabel("优惠券名称:"), gbc); // 添加标签
        gbc.gridx = 1; // 设置列索引为1
        JTextField nameField = new JTextField(20); // 创建文本框
        contentPanel.add(nameField, gbc); // 添加文本框

        // 如果是打折券类型
        if (type.equals("discount")) {
            // 折扣率输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 1; // 设置行索引为1
            contentPanel.add(new JLabel("折扣率(如8表示8折):"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            JTextField discountField = new JTextField("8", 20); // 创建折扣率输入框，默认值0.8
            contentPanel.add(discountField, gbc); // 添加文本框

            // 最低消费输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 2; // 设置行索引为2
            contentPanel.add(new JLabel("最低消费金额:"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            JTextField minAmountField = new JTextField("100", 20); // 创建最低消费输入框，默认值100
            contentPanel.add(minAmountField, gbc); // 添加文本框

            // 发放数量输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 3; // 设置行索引为3
            contentPanel.add(new JLabel("发放数量:"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            JTextField quantityField = new JTextField("100", 20); // 创建数量输入框，默认值100
            contentPanel.add(quantityField, gbc); // 添加文本框

            // 有效期开始日期输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 4; // 设置行索引为4
            contentPanel.add(new JLabel("有效期开始(yyyy-MM-dd):"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            // 创建日期输入框，默认值为当前日期
            JTextField startField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()), 20);
            contentPanel.add(startField, gbc); // 添加文本框

            // 有效期结束日期输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 5; // 设置行索引为5
            contentPanel.add(new JLabel("有效期结束(yyyy-MM-dd):"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            // 创建日期输入框，默认值为30天后
            JTextField endField = new JTextField(new SimpleDateFormat("yyyy-MM-dd")
                    .format(new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)), 20);
            contentPanel.add(endField, gbc); // 添加文本框

            addDialog.add(contentPanel, BorderLayout.CENTER); // 将内容面板添加到中央

            // 保存按钮面板
            JPanel buttonPanel = new JPanel(); // 创建按钮面板
            JButton saveButton = new JButton("保存"); // 创建保存按钮
            saveButton.addActionListener(e -> { // 添加点击事件
                try {
                    // 解析输入的参数
                    double discount = Double.parseDouble(discountField.getText()); // 解析折扣率
                    double minAmount = Double.parseDouble(minAmountField.getText()); // 解析最低消费
                    int quantity = Integer.parseInt(quantityField.getText()); // 解析数量
                    Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse(startField.getText()); // 解析开始日期
                    Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse(endField.getText()); // 解析结束日期

                    // 用户输入8表示8折，需要转换为0.8
                    double discountRate = discount / 10;
                    // 调用服务创建打折券
                    couponService.createDiscountCoupon(currentUser.getId(), nameField.getText(),
                            discountRate, minAmount, quantity, startDate, endDate, product.getId());
                    JOptionPane.showMessageDialog(addDialog, "商品专属打折券创建成功"); // 显示成功提示
                    addDialog.dispose(); // 关闭对话框
                } catch (Exception ex) { // 捕获异常
                    JOptionPane.showMessageDialog(addDialog, "输入格式错误: " + ex.getMessage()); // 显示错误提示
                }
            });
            buttonPanel.add(saveButton); // 添加保存按钮
            addDialog.add(buttonPanel, BorderLayout.SOUTH); // 将按钮面板添加到南部
        } else {
            // 如果是现金券类型
            // 现金金额输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 1; // 设置行索引为1
            contentPanel.add(new JLabel("现金金额:"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            JTextField cashField = new JTextField("50", 20); // 创建现金金额输入框，默认值50
            contentPanel.add(cashField, gbc); // 添加文本框

            // 最低消费输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 2; // 设置行索引为2
            contentPanel.add(new JLabel("最低消费金额:"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            JTextField minAmountField = new JTextField("200", 20); // 创建最低消费输入框，默认值200
            contentPanel.add(minAmountField, gbc); // 添加文本框

            // 发放数量输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 3; // 设置行索引为3
            contentPanel.add(new JLabel("发放数量:"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            JTextField quantityField = new JTextField("50", 20); // 创建数量输入框，默认值50
            contentPanel.add(quantityField, gbc); // 添加文本框

            // 有效期开始日期输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 4; // 设置行索引为4
            contentPanel.add(new JLabel("有效期开始(yyyy-MM-dd):"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            // 创建日期输入框，默认值为当前日期
            JTextField startField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()), 20);
            contentPanel.add(startField, gbc); // 添加文本框

            // 有效期结束日期输入框
            gbc.gridx = 0; // 设置列索引为0
            gbc.gridy = 5; // 设置行索引为5
            contentPanel.add(new JLabel("有效期结束(yyyy-MM-dd):"), gbc); // 添加标签
            gbc.gridx = 1; // 设置列索引为1
            // 创建日期输入框，默认值为30天后
            JTextField endField = new JTextField(new SimpleDateFormat("yyyy-MM-dd")
                    .format(new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)), 20);
            contentPanel.add(endField, gbc); // 添加文本框

            addDialog.add(contentPanel, BorderLayout.CENTER); // 将内容面板添加到中央

            // 保存按钮面板
            JPanel buttonPanel = new JPanel(); // 创建按钮面板
            JButton saveButton = new JButton("保存"); // 创建保存按钮
            saveButton.addActionListener(e -> { // 添加点击事件
                try {
                    // 解析输入的参数
                    double cashAmount = Double.parseDouble(cashField.getText()); // 解析现金金额
                    double minAmount = Double.parseDouble(minAmountField.getText()); // 解析最低消费
                    int quantity = Integer.parseInt(quantityField.getText()); // 解析数量
                    Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse(startField.getText()); // 解析开始日期
                    Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse(endField.getText()); // 解析结束日期

                    // 调用服务创建现金券
                    couponService.createCashCoupon(currentUser.getId(), nameField.getText(),
                            cashAmount, minAmount, quantity, startDate, endDate, product.getId());
                    JOptionPane.showMessageDialog(addDialog, "商品专属现金券创建成功"); // 显示成功提示
                    addDialog.dispose(); // 关闭对话框
                } catch (Exception ex) { // 捕获异常
                    JOptionPane.showMessageDialog(addDialog, "输入格式错误: " + ex.getMessage()); // 显示错误提示
                }
            });
            buttonPanel.add(saveButton); // 添加保存按钮
            addDialog.add(buttonPanel, BorderLayout.SOUTH); // 将按钮面板添加到南部
        }

        addDialog.setVisible(true); // 显示对话框
    }

    /**
     * 显示地址选择对话框
     * 
     * @param addresses 地址列表
     * @return 用户选择的地址对象
     */
    private Address showAddressSelectionDialog(List<Address> addresses) {
        // 将地址列表转换为数组
        Address[] addressArray = addresses.toArray(new Address[0]);
        // 显示输入对话框让用户选择地址
        Address selected = (Address) JOptionPane.showInputDialog(
                this, // 父组件
                "请选择收货地址：", // 提示信息
                "选择地址", // 标题
                JOptionPane.QUESTION_MESSAGE, // 消息类型
                null, // 图标
                addressArray, // 选项数组
                addressArray[0]); // 默认选中项
        return selected; // 返回用户选择的地址
    }

    /**
     * 更新收藏按钮状态
     */
    private void updateFavoriteButton() {
        if (favoriteButton == null) {
            return;
        }
        boolean isFavorited = favoriteService.isFavorited(currentUser.getId(), product.getId());
        if (isFavorited) {
            favoriteButton.setText("已收藏");
            ButtonStyle.setWarningStyle(favoriteButton);
        } else {
            favoriteButton.setText("收藏");
            ButtonStyle.setDefaultStyle(favoriteButton);
        }
    }

    /**
     * 显示评论对话框
     */
    private void showReviewsDialog() {
        // 创建评论对话框
        JDialog reviewsDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "商品评论", true);
        reviewsDialog.setSize(600, 500);
        reviewsDialog.setLocationRelativeTo(this);
        reviewsDialog.setLayout(new BorderLayout());

        // 获取评论列表
        List<Review> reviews = reviewService.getReviewsByProductId(product.getId());

        if (reviews.isEmpty()) {
            // 暂无评论
            JPanel emptyPanel = new JPanel();
            emptyPanel.setLayout(new BorderLayout());
            emptyPanel.setBorder(BorderFactory.createEmptyBorder(50, 20, 50, 20));

            JLabel emptyLabel = new JLabel("暂无评论");
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 18));
            emptyLabel.setForeground(new Color(149, 165, 166));
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            emptyPanel.add(emptyLabel, BorderLayout.CENTER);

            reviewsDialog.add(emptyPanel, BorderLayout.CENTER);
        } else {
            // 创建评论列表面板
            JPanel reviewsPanel = new JPanel();
            reviewsPanel.setLayout(new BoxLayout(reviewsPanel, BoxLayout.Y_AXIS));
            reviewsPanel.setBackground(Color.WHITE);

            for (Review review : reviews) {
                JPanel reviewCard = createReviewCard(review);
                reviewsPanel.add(reviewCard);
                reviewsPanel.add(Box.createVerticalStrut(10));
            }

            // 创建滚动面板
            JScrollPane scrollPane = new JScrollPane(reviewsPanel);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            reviewsDialog.add(scrollPane, BorderLayout.CENTER);
        }

        // 创建底部按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton closeButton = new JButton("关闭");
        ButtonStyle.setDefaultStyle(closeButton);
        closeButton.addActionListener(e -> reviewsDialog.dispose());
        buttonPanel.add(closeButton);

        reviewsDialog.add(buttonPanel, BorderLayout.SOUTH);
        reviewsDialog.setVisible(true);
    }

    /**
     * 创建评论卡片
     */
    private JPanel createReviewCard(Review review) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        // 左侧：用户头像
        JPanel avatarPanel = new JPanel();
        avatarPanel.setLayout(new BorderLayout());
        avatarPanel.setPreferredSize(new Dimension(50, 50));
        avatarPanel.setBackground(new Color(59, 130, 246));
        avatarPanel.setBorder(BorderFactory.createLineBorder(new Color(59, 130, 246), 1, true));

        // 用户名首字符作为头像
        String displayName = review.getUsername() != null ? review.getUsername() : "用户";
        String maskedName = maskUsername(displayName);
        String avatarText = maskedName.substring(maskedName.length() - 1);

        JLabel avatarLabel = new JLabel(avatarText);
        avatarLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        avatarPanel.add(avatarLabel, BorderLayout.CENTER);

        card.add(avatarPanel, BorderLayout.WEST);

        // 右侧：评论内容
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        // 用户名和评分
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(maskedName);
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nameLabel.setForeground(new Color(30, 30, 30));
        headerPanel.add(nameLabel);

        // 星级评分
        String stars = "";
        for (int i = 0; i < 5; i++) {
            if (i < review.getRating()) {
                stars += "★";
            } else {
                stars += "☆";
            }
        }
        JLabel ratingLabel = new JLabel(stars);
        ratingLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        ratingLabel.setForeground(new Color(255, 193, 7));
        headerPanel.add(ratingLabel);

        // 评论时间
        if (review.getCreateTime() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            JLabel timeLabel = new JLabel(sdf.format(review.getCreateTime()));
            timeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            timeLabel.setForeground(new Color(149, 165, 166));
            headerPanel.add(timeLabel);
        }

        contentPanel.add(headerPanel);

        // 评论内容
        JLabel contentLabel = new JLabel("<html><body style='width: 400px;'>" + review.getContent() + "</body></html>");
        contentLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contentLabel.setForeground(new Color(60, 60, 60));
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(contentLabel);

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * 用户名脱敏处理
     * 超过两个字符的用*遮挡除了后面两个字符
     * 只有两个字符的前面的字符用*隐藏
     */
    private String maskUsername(String username) {
        if (username == null || username.isEmpty()) {
            return "用户";
        }
        int length = username.length();
        if (length <= 2) {
            return "*" + username.substring(1);
        } else {
            StringBuilder masked = new StringBuilder();
            for (int i = 0; i < length - 2; i++) {
                masked.append("*");
            }
            masked.append(username.substring(length - 2));
            return masked.toString();
        }
    }
}
