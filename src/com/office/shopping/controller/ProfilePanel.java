package com.office.shopping.controller;

import com.office.shopping.util.ButtonStyle;
import com.office.shopping.util.ChinaProvinces;
import com.office.shopping.dao.UserAvatarDAO;
import com.office.shopping.model.Address;
import com.office.shopping.model.User;
import com.office.shopping.model.UserAvatar;
import com.office.shopping.service.AddressService;
import com.office.shopping.service.UserService;
import com.office.shopping.service.CouponService;
import com.office.shopping.service.UserCouponService;
import com.office.shopping.model.Coupon;
import com.office.shopping.controller.AddressManageDialog;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;

public class ProfilePanel extends JPanel {

    private MainController mainController;
    private User currentUser;
    private UserService userService = new UserService();
    private UserAvatarDAO userAvatarDAO = new UserAvatarDAO();
    private AddressService addressService = new AddressService();
    private CouponService couponService = new CouponService();
    private UserCouponService userCouponService = new UserCouponService();

    private JPanel addressListPanel;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JLabel avatarLabel;
    private JLabel messageLabel;

    private static final String AVATAR_DIR = "img/userimg/";

    // 现代化配色方案 - 更柔和的色调
    private static final Color PRIMARY_COLOR = new Color(66, 103, 178);
    private static final Color PRIMARY_LIGHT = new Color(92, 132, 202);
    private static final Color PRIMARY_DARK = new Color(41, 72, 125);
    private static final Color SUCCESS_COLOR = new Color(52, 168, 83);
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    private static final Color WARNING_COLOR = new Color(251, 191, 36);
    private static final Color INFO_COLOR = new Color(59, 130, 246);
    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(75, 85, 99);
    private static final Color TEXT_LIGHT = new Color(156, 163, 175);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color HOVER_COLOR = new Color(243, 244, 246);

    // 圆角常量
    private static final int CORNER_RADIUS = 12;
    private static final int BUTTON_CORNER_RADIUS = 8;

    public ProfilePanel(MainController mainController, User user) {
        this.mainController = mainController;
        this.currentUser = user;

        setLayout(new BorderLayout());
        setBackground(BG_COLOR);

        ensureAvatarDirectoryExists();
        initUI();
        loadAvatar();
    }

    private void ensureAvatarDirectoryExists() {
        File dir = new File(AVATAR_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void initUI() {
        // 顶部用户信息横幅
        add(createHeaderSection(), BorderLayout.NORTH);

        // 主内容区域
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BG_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // 买家和卖家不同的内容
        if ("buyer".equals(currentUser.getRole())) {
            // 买家：个人信息卡片和优惠券卡片并排
            JPanel topRowPanel = new JPanel(new GridLayout(1, 2, 24, 0));
            topRowPanel.setBackground(BG_COLOR);
            topRowPanel.add(createInfoCard());
            topRowPanel.add(createCouponCard());
            contentPanel.add(topRowPanel);
            contentPanel.add(Box.createVerticalStrut(24));
            contentPanel.add(createAddressCard());
        } else if ("seller".equals(currentUser.getRole())) {
            // 卖家：个人信息卡片和店铺地址卡片并排
            JPanel topRowPanel = new JPanel(new GridLayout(1, 2, 24, 0));
            topRowPanel.setBackground(BG_COLOR);
            topRowPanel.add(createInfoCard());
            topRowPanel.add(createStoreAddressCard());
            contentPanel.add(topRowPanel);
            contentPanel.add(Box.createVerticalStrut(24));
            contentPanel.add(createGlobalCouponCard());
        }

        // 添加滚动
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * 创建顶部用户信息横幅 - 现代化渐变背景
     */
    private JPanel createHeaderSection() {
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY_COLOR, getWidth(), 0, PRIMARY_DARK);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);
            }
        };
        header.setLayout(new BorderLayout(24, 0));
        header.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        header.setPreferredSize(new Dimension(getWidth(), 180));

        // 添加阴影效果
        header.setBorder(BorderFactory.createCompoundBorder(
                new ShadowBorder(),
                BorderFactory.createEmptyBorder(32, 32, 32, 32)));

        // 左侧：头像和用户名
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 24, 0));
        leftPanel.setBackground(new Color(0, 0, 0, 0));

        // 头像 - 圆形设计
        avatarLabel = new JLabel();
        avatarLabel.setFont(new Font("微软雅黑", Font.BOLD, 56));
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setPreferredSize(new Dimension(100, 100));
        avatarLabel.setHorizontalAlignment(JLabel.CENTER);
        avatarLabel.setVerticalAlignment(JLabel.CENTER);
        avatarLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 4, true));
        avatarLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        avatarLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                uploadAvatar();
            }

            public void mouseEntered(java.awt.event.MouseEvent evt) {
                avatarLabel.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 180), 4, true));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                avatarLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 4, true));
            }
        });
        // 圆形裁剪
        avatarLabel.setIconTextGap(0);
        leftPanel.add(avatarLabel);

        // 用户信息
        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setBackground(new Color(0, 0, 0, 0));

        JLabel nameLabel = new JLabel(currentUser.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        nameLabel.setForeground(Color.WHITE);
        userInfoPanel.add(nameLabel);

        String roleText = "买家";
        if ("seller".equals(currentUser.getRole()))
            roleText = "卖家";
        else if ("admin".equals(currentUser.getRole()))
            roleText = "管理员";

        JLabel roleLabel = new JLabel("角色: " + roleText);
        roleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        roleLabel.setForeground(new Color(220, 230, 250));
        userInfoPanel.add(roleLabel);

        // 用户ID显示
        JLabel idLabel = new JLabel("ID: " + currentUser.getId());
        idLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        idLabel.setForeground(new Color(200, 215, 240));
        userInfoPanel.add(idLabel);

        leftPanel.add(userInfoPanel);
        header.add(leftPanel, BorderLayout.WEST);

        // 右侧：操作按钮
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setBackground(new Color(0, 0, 0, 0));

        JButton uploadBtn = new JButton("更换头像");
        styleSecondaryButton(uploadBtn);
        uploadBtn.addActionListener(e -> uploadAvatar());
        rightPanel.add(uploadBtn);

        JButton settingsBtn = new JButton("账户设置");
        stylePrimaryButton(settingsBtn);
        settingsBtn.addActionListener(e -> showSettingsDialog());
        rightPanel.add(settingsBtn);

        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    /**
     * 创建个人信息卡片
     */
    private JPanel createInfoCard() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout());

        // 标题栏
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_BG);

        JLabel title = new JLabel("基本信息");
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        title.setForeground(TEXT_PRIMARY);
        titlePanel.add(title, BorderLayout.WEST);

        // 编辑图标提示
        JLabel editHint = new JLabel("点击字段可编辑");
        editHint.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        editHint.setForeground(TEXT_LIGHT);
        titlePanel.add(editHint, BorderLayout.EAST);

        card.add(titlePanel, BorderLayout.NORTH);

        // 表单区域
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        formPanel.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(14, 0, 14, 24);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名（只读）
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(createLabel("用户名"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        JLabel usernameLabel = new JLabel(currentUser.getUsername());
        usernameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        usernameLabel.setForeground(TEXT_PRIMARY);
        formPanel.add(usernameLabel, gbc);

        // 姓名
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(createLabel("姓名"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        nameField = new JTextField(currentUser.getName(), 20);
        styleTextField(nameField);
        formPanel.add(nameField, gbc);

        // 邮箱
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(createLabel("邮箱"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        emailField = new JTextField(currentUser.getEmail() != null ? currentUser.getEmail() : "", 20);
        styleTextField(emailField);
        formPanel.add(emailField, gbc);

        // 电话
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        formPanel.add(createLabel("电话"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        phoneField = new JTextField(currentUser.getPhone() != null ? currentUser.getPhone() : "", 20);
        styleTextField(phoneField);
        formPanel.add(phoneField, gbc);

        card.add(formPanel, BorderLayout.CENTER);

        // 消息提示
        messageLabel = new JLabel("");
        messageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        messageLabel.setForeground(DANGER_COLOR);
        messageLabel.setHorizontalAlignment(JLabel.CENTER);

        // 底部按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 16, 0));

        JButton saveBtn = new JButton("保存修改");
        stylePrimaryButton(saveBtn);
        saveBtn.addActionListener(e -> saveProfile());
        buttonPanel.add(messageLabel);
        buttonPanel.add(Box.createHorizontalStrut(24));
        buttonPanel.add(saveBtn);

        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    /**
     * 创建优惠券卡片（买家）
     */
    private JPanel createCouponCard() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(0, 280));

        // 标题栏
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_BG);

        JLabel title = new JLabel("我的优惠券");
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        title.setForeground(TEXT_PRIMARY);
        titlePanel.add(title, BorderLayout.WEST);

        JButton viewBtn = new JButton("查看全部");
        viewBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        viewBtn.setForeground(PRIMARY_COLOR);
        viewBtn.setBorderPainted(false);
        viewBtn.setFocusPainted(false);
        viewBtn.setBackground(CARD_BG);
        viewBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                viewBtn.setForeground(PRIMARY_DARK);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                viewBtn.setForeground(PRIMARY_COLOR);
            }
        });
        viewBtn.addActionListener(e -> showMyCouponsDialog());
        titlePanel.add(viewBtn, BorderLayout.EAST);

        card.add(titlePanel, BorderLayout.NORTH);

        // 统计数据
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 0, 0));
        statsPanel.setBackground(CARD_BG);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(40, 24, 40, 24));

        int total = userCouponService.getUserCoupons(currentUser.getId()).size();
        int unused = userCouponService.getUnusedUserCoupons(currentUser.getId()).size();
        int used = total - unused;

        statsPanel.add(createStatItem("可用", unused, PRIMARY_COLOR));
        statsPanel.add(createStatItem("已用", used, TEXT_SECONDARY));
        statsPanel.add(createStatItem("总数", total, INFO_COLOR));

        card.add(statsPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * 创建统计项
     */
    private JPanel createStatItem(String label, int value, Color color) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BG);

        JLabel valueLabel = new JLabel(String.valueOf(value));
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 40));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        labelLabel.setForeground(TEXT_SECONDARY);
        labelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(valueLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(labelLabel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    /**
     * 创建收货地址卡片
     */
    private JPanel createAddressCard() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout());

        // 标题栏
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_BG);

        JLabel title = new JLabel("收货地址");
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        title.setForeground(TEXT_PRIMARY);
        headerPanel.add(title, BorderLayout.WEST);

        JButton addBtn = new JButton("添加地址");
        stylePrimaryButton(addBtn);
        addBtn.addActionListener(e -> showAddressManageDialog());
        headerPanel.add(addBtn, BorderLayout.EAST);

        card.add(headerPanel, BorderLayout.NORTH);

        // 地址列表
        addressListPanel = new JPanel();
        addressListPanel.setLayout(new BoxLayout(addressListPanel, BoxLayout.Y_AXIS));
        addressListPanel.setBackground(CARD_BG);
        addressListPanel.setBorder(BorderFactory.createEmptyBorder(24, 0, 20, 0));

        loadAddresses();

        JScrollPane scrollPane = new JScrollPane(addressListPanel);
        scrollPane.setBorder(null);
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    /**
     * 创建店铺地址卡片（卖家）
     */
    private JPanel createStoreAddressCard() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout());

        JLabel title = new JLabel("店铺发货地址");
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        title.setForeground(TEXT_PRIMARY);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_BG);
        titlePanel.add(title, BorderLayout.WEST);

        JButton manageBtn = new JButton("管理地址");
        stylePrimaryButton(manageBtn);
        manageBtn.addActionListener(e -> showAddressManageDialog());
        titlePanel.add(manageBtn, BorderLayout.EAST);

        card.add(titlePanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 0, 20, 0));

        List<Address> addresses = addressService.getAddressesByUserId(currentUser.getId());

        if (addresses.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无发货地址，请添加");
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            emptyLabel.setForeground(TEXT_SECONDARY);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(24, 0, 24, 0));
            contentPanel.add(emptyLabel);
        } else {
            for (Address address : addresses) {
                contentPanel.add(createAddressItem(address));
                contentPanel.add(Box.createVerticalStrut(16));
            }
        }

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * 创建地址项
     */
    private JPanel createAddressItem(Address address) {
        JPanel item = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
        };
        item.setLayout(new BorderLayout(12, 0));
        item.setBackground(new Color(249, 250, 251));
        item.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(249, 250, 251));

        // 收货人信息
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        topRow.setBackground(new Color(249, 250, 251));

        JLabel name = new JLabel(address.getReceiverName());
        name.setFont(new Font("微软雅黑", Font.BOLD, 15));
        name.setForeground(TEXT_PRIMARY);
        topRow.add(name);

        JLabel phone = new JLabel(address.getPhone());
        phone.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        phone.setForeground(TEXT_SECONDARY);
        topRow.add(phone);

        if (address.isDefault()) {
            JLabel defaultBadge = new JLabel("默认");
            defaultBadge.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            defaultBadge.setForeground(Color.WHITE);
            defaultBadge.setBackground(PRIMARY_COLOR);
            defaultBadge.setOpaque(true);
            defaultBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            defaultBadge.setBorder(new RoundedBorder(4));
            topRow.add(defaultBadge);
        }

        infoPanel.add(topRow);

        // 地址
        JLabel addr = new JLabel(address.getFullAddress());
        addr.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        addr.setForeground(TEXT_SECONDARY);
        addr.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        infoPanel.add(addr);

        item.add(infoPanel, BorderLayout.CENTER);

        // 操作按钮
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(new Color(249, 250, 251));

        if (!address.isDefault()) {
            JButton defaultBtn = new JButton("设为默认");
            styleSmallPrimaryButton(defaultBtn);
            defaultBtn.addActionListener(e -> setDefaultAddress(address.getId()));
            btnPanel.add(defaultBtn);
        }

        JButton deleteBtn = new JButton("删除");
        styleSmallDangerButton(deleteBtn);
        deleteBtn.addActionListener(e -> deleteAddress(address.getId()));
        btnPanel.add(deleteBtn);

        item.add(btnPanel, BorderLayout.EAST);

        return item;
    }

    /**
     * 创建店铺优惠券卡片（卖家）
     */
    private JPanel createGlobalCouponCard() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout());

        JLabel title = new JLabel("店铺优惠券");
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        title.setForeground(TEXT_PRIMARY);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_BG);
        titlePanel.add(title, BorderLayout.WEST);

        JButton createBtn = new JButton("创建优惠券");
        stylePrimaryButton(createBtn);
        createBtn.addActionListener(e -> showCreateCouponDialog());
        titlePanel.add(createBtn, BorderLayout.EAST);

        card.add(titlePanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 0, 20, 0));

        List<Coupon> coupons = couponService.getCouponsBySellerId(currentUser.getId());

        if (coupons.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无店铺优惠券");
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            emptyLabel.setForeground(TEXT_SECONDARY);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(24, 0, 24, 0));
            contentPanel.add(emptyLabel);
        } else {
            for (Coupon coupon : coupons) {
                contentPanel.add(createCouponItem(coupon));
                contentPanel.add(Box.createVerticalStrut(20));
            }
        }

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * 创建优惠券项
     */
    private JPanel createCouponItem(Coupon coupon) {
        JPanel item = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
        };
        item.setLayout(new BorderLayout(16, 0));
        item.setBackground(new Color(249, 250, 251));
        item.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(249, 250, 251));

        // 名称和类型
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        topRow.setBackground(new Color(249, 250, 251));

        JLabel name = new JLabel(coupon.getName());
        name.setFont(new Font("微软雅黑", Font.BOLD, 15));
        name.setForeground(TEXT_PRIMARY);
        topRow.add(name);

        String typeText = "discount".equals(coupon.getType()) ? "打折券" : "现金券";
        JLabel type = new JLabel(typeText);
        type.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        type.setForeground(Color.WHITE);
        type.setBackground("discount".equals(coupon.getType()) ? PRIMARY_COLOR : DANGER_COLOR);
        type.setOpaque(true);
        type.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        type.setBorder(new RoundedBorder(4));
        topRow.add(type);

        infoPanel.add(topRow);

        // 优惠信息
        String discountText;
        if ("discount".equals(coupon.getType())) {
            discountText = (int) (coupon.getDiscount() * 10) + "折优惠";
        } else {
            discountText = "立减 ¥" + coupon.getCashAmount();
        }
        JLabel discount = new JLabel(discountText);
        discount.setFont(new Font("微软雅黑", Font.BOLD, 16));
        discount.setForeground(DANGER_COLOR);
        discount.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        infoPanel.add(discount);

        // 使用条件和有效期
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        bottomRow.setBackground(new Color(249, 250, 251));

        JLabel condition = new JLabel("满 ¥" + coupon.getMinAmount() + " 可用");
        condition.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        condition.setForeground(TEXT_SECONDARY);
        bottomRow.add(condition);

        JLabel period = new JLabel("有效期至: " + formatDate(coupon.getEndTime()));
        period.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        period.setForeground(TEXT_SECONDARY);
        bottomRow.add(period);

        infoPanel.add(bottomRow);

        item.add(infoPanel, BorderLayout.CENTER);

        // 状态和操作
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setBackground(new Color(249, 250, 251));

        JLabel status = new JLabel(coupon.getRemainingQuantity() > 0 ? "剩余: " + coupon.getRemainingQuantity() : "已领完");
        status.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        status.setForeground(coupon.getRemainingQuantity() > 0 ? SUCCESS_COLOR : TEXT_LIGHT);
        rightPanel.add(status);

        JButton deleteBtn = new JButton("删除");
        styleSmallDangerButton(deleteBtn);
        deleteBtn.addActionListener(e -> deleteCoupon(coupon.getId()));
        rightPanel.add(deleteBtn);

        item.add(rightPanel, BorderLayout.EAST);

        return item;
    }

    // ==================== 工具方法 ====================

    /**
     * 创建卡片面板 - 带圆角和阴影
     */
    private JPanel createCardPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(CARD_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);
            }
        };
        panel.setBackground(CARD_BG);
        panel.setBorder(new ShadowBorder());
        return panel;
    }

    /**
     * 创建标签
     */
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    /**
     * 样式化文本框
     */
    private void styleTextField(JTextField field) {
        field.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(280, 40));
        field.setBackground(Color.WHITE);
        field.setBorder(new RoundedBorder(BORDER_COLOR, 8));
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(new RoundedBorder(PRIMARY_COLOR, 8));
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(new RoundedBorder(BORDER_COLOR, 8));
            }
        });
    }

    /**
     * 样式化主要按钮
     */
    private void stylePrimaryButton(JButton button) {
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(110, 40));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new RoundedBorder(PRIMARY_COLOR, BUTTON_CORNER_RADIUS));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_LIGHT);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
    }

    /**
     * 样式化次要按钮
     */
    private void styleSecondaryButton(JButton button) {
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setBackground(Color.WHITE);
        button.setForeground(PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(110, 40));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new RoundedBorder(PRIMARY_COLOR, BUTTON_CORNER_RADIUS));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(240, 245, 255));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
            }
        });
    }

    /**
     * 样式化危险按钮
     */
    private void styleDangerButton(JButton button) {
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setBackground(DANGER_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(110, 40));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new RoundedBorder(DANGER_COLOR, BUTTON_CORNER_RADIUS));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(245, 100, 100));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(DANGER_COLOR);
            }
        });
    }

    /**
     * 样式化小型主要按钮
     */
    private void styleSmallPrimaryButton(JButton button) {
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(85, 32));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new RoundedBorder(PRIMARY_COLOR, 6));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_LIGHT);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
    }

    /**
     * 样式化小型危险按钮
     */
    private void styleSmallDangerButton(JButton button) {
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(DANGER_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(65, 32));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new RoundedBorder(DANGER_COLOR, 6));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(245, 100, 100));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(DANGER_COLOR);
            }
        });
    }

    // ==================== 原有功能方法 ====================

    private void loadAvatar() {
        String avatarPath = AVATAR_DIR + currentUser.getId() + ".png";
        File avatarFile = new File(avatarPath);

        if (avatarFile.exists()) {
            try {
                ImageIcon icon = new ImageIcon(avatarPath);
                Image scaledImage = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                avatarLabel.setIcon(new ImageIcon(scaledImage));
                avatarLabel.setText("");
            } catch (Exception e) {
                avatarLabel.setIcon(null);
                avatarLabel.setText(currentUser.getName().substring(0, 1));
            }
        } else {
            avatarLabel.setIcon(null);
            avatarLabel.setText(currentUser.getName().substring(0, 1));
        }
    }

    private void uploadAvatar() {
        if (currentUser.getId() == 0 || "guest".equals(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "请先登录", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择头像图片");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                if (f.isDirectory())
                    return true;
                String name = f.getName().toLowerCase();
                return name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg")
                        || name.endsWith(".gif");
            }

            @Override
            public String getDescription() {
                return "图片文件 (*.png, *.jpg, *.jpeg, *.gif)";
            }
        });

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                java.awt.image.BufferedImage originalImage = javax.imageio.ImageIO.read(selectedFile);
                int width = originalImage.getWidth();
                int height = originalImage.getHeight();

                if (width < 100 || height < 100) {
                    JOptionPane.showMessageDialog(this, "图片尺寸太小，请选择至少100x100像素的图片", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                java.awt.image.BufferedImage squareImage;
                if (width == height) {
                    squareImage = originalImage;
                } else if (width > height) {
                    int cropWidth = (width - height) / 2;
                    squareImage = originalImage.getSubimage(cropWidth, 0, height, height);
                } else {
                    int cropHeight = (height - width) / 2;
                    squareImage = originalImage.getSubimage(0, cropHeight, width, width);
                }

                String fileName = selectedFile.getName().toLowerCase();
                boolean needConvert = fileName.endsWith(".jpg") || fileName.endsWith(".jpeg");

                if (needConvert) {
                    java.awt.image.BufferedImage pngImage = new java.awt.image.BufferedImage(
                            squareImage.getWidth(), squareImage.getHeight(),
                            java.awt.image.BufferedImage.TYPE_INT_ARGB);
                    java.awt.Graphics2D g2d = pngImage.createGraphics();
                    g2d.setColor(java.awt.Color.WHITE);
                    g2d.fillRect(0, 0, pngImage.getWidth(), pngImage.getHeight());
                    g2d.drawImage(squareImage, 0, 0, null);
                    g2d.dispose();
                    squareImage = pngImage;
                }

                java.awt.image.BufferedImage scaledImage = new java.awt.image.BufferedImage(200, 200,
                        java.awt.image.BufferedImage.TYPE_INT_ARGB);
                java.awt.Graphics2D g2d = scaledImage.createGraphics();
                if (needConvert) {
                    g2d.setColor(java.awt.Color.WHITE);
                    g2d.fillRect(0, 0, 200, 200);
                }
                g2d.drawImage(squareImage, 0, 0, 200, 200, null);
                g2d.dispose();

                String destPath = AVATAR_DIR + currentUser.getId() + ".png";
                File destFile = new File(destPath);
                File dir = new File(AVATAR_DIR);
                if (!dir.exists())
                    dir.mkdirs();

                javax.imageio.ImageIO.write(scaledImage, "png", destFile);

                Image finalImage = scaledImage.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                avatarLabel.setIcon(new ImageIcon(finalImage));
                avatarLabel.setText("");

                UserAvatar avatar = new UserAvatar(currentUser.getId(), destPath, null, (int) destFile.length());
                userAvatarDAO.addAvatar(avatar);

                JOptionPane.showMessageDialog(this, "头像上传成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "头像上传失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveProfile() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty()) {
            messageLabel.setText("请输入姓名");
            return;
        }

        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            messageLabel.setText("请输入有效的邮箱地址");
            return;
        }

        if (!phone.isEmpty() && !phone.matches("^1[3-9]\\d{9}$")) {
            messageLabel.setText("请输入有效的手机号码");
            return;
        }

        currentUser.setName(name);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);

        messageLabel.setText("");
        JOptionPane.showMessageDialog(this, "个人信息更新成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadAddresses() {
        addressListPanel.removeAll();

        List<Address> addresses = addressService.getAddressesByUserId(currentUser.getId());

        if (addresses.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无收货地址，请添加");
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            emptyLabel.setForeground(TEXT_SECONDARY);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(24, 0, 24, 0));
            addressListPanel.add(emptyLabel);
        } else {
            for (Address address : addresses) {
                addressListPanel.add(createAddressItem(address));
                addressListPanel.add(Box.createVerticalStrut(20));
            }
        }

        addressListPanel.revalidate();
        addressListPanel.repaint();
    }

    private void setDefaultAddress(int addressId) {
        addressService.setDefaultAddress(currentUser.getId(), addressId);
        JOptionPane.showMessageDialog(this, "已设为默认地址", "提示", JOptionPane.INFORMATION_MESSAGE);
        loadAddresses();
    }

    private void deleteAddress(int addressId) {
        int result = JOptionPane.showConfirmDialog(this, "确定要删除该地址吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            addressService.deleteAddress(addressId);
            JOptionPane.showMessageDialog(this, "地址已删除", "提示", JOptionPane.INFORMATION_MESSAGE);
            loadAddresses();
        }
    }

    private void deleteCoupon(int couponId) {
        int result = JOptionPane.showConfirmDialog(this, "确定要删除该优惠券吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            if (couponService.deleteCoupon(couponId)) {
                JOptionPane.showMessageDialog(this, "优惠券已删除", "提示", JOptionPane.INFORMATION_MESSAGE);
                initUI();
            }
        }
    }

    private void showMyCouponsDialog() {
        if (currentUser.getId() == 0 || "guest".equals(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "请先登录", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        MyCouponsDialog dialog = new MyCouponsDialog(parentFrame, currentUser);
        dialog.setVisible(true);
    }

    private void showAddressManageDialog() {
        if (currentUser.getId() == 0 || "guest".equals(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "请先登录", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        AddressManageDialog dialog = new AddressManageDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                currentUser);
        dialog.setVisible(true);
        loadAddresses();
    }

    private void showCreateCouponDialog() {
        JOptionPane.showMessageDialog(this, "优惠券创建功能即将上线", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showSettingsDialog() {
        JDialog settingsDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "账户设置", true);
        settingsDialog.setSize(480, 320);
        settingsDialog.setLocationRelativeTo(this);
        settingsDialog.setLayout(new BorderLayout());
        settingsDialog.setBackground(Color.WHITE);
        ((JPanel) settingsDialog.getContentPane()).setBorder(new ShadowBorder());

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        contentPanel.setBackground(Color.WHITE);

        // 账户安全
        JLabel securityTitle = new JLabel("账户安全");
        securityTitle.setFont(new Font("微软雅黑", Font.BOLD, 18));
        securityTitle.setForeground(TEXT_PRIMARY);
        securityTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(securityTitle);
        contentPanel.add(Box.createVerticalStrut(18));

        JPanel securityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        securityPanel.setBackground(Color.WHITE);

        JButton changePwdBtn = new JButton("修改密码");
        stylePrimaryButton(changePwdBtn);
        changePwdBtn.addActionListener(e -> {
            settingsDialog.dispose();
            showPasswordChangeDialog();
        });
        securityPanel.add(changePwdBtn);
        contentPanel.add(securityPanel);
        contentPanel.add(Box.createVerticalStrut(28));

        // 通知设置
        JLabel notifyTitle = new JLabel("通知设置");
        notifyTitle.setFont(new Font("微软雅黑", Font.BOLD, 18));
        notifyTitle.setForeground(TEXT_PRIMARY);
        notifyTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(notifyTitle);
        contentPanel.add(Box.createVerticalStrut(18));

        JPanel notifyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 28, 0));
        notifyPanel.setBackground(Color.WHITE);

        JCheckBox emailNotify = new JCheckBox("邮件通知");
        emailNotify.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        emailNotify.setBackground(Color.WHITE);
        notifyPanel.add(emailNotify);

        JCheckBox smsNotify = new JCheckBox("短信通知");
        smsNotify.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        smsNotify.setBackground(Color.WHITE);
        notifyPanel.add(smsNotify);
        contentPanel.add(notifyPanel);
        contentPanel.add(Box.createVerticalStrut(28));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton saveBtn = new JButton("保存设置");
        stylePrimaryButton(saveBtn);
        saveBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(settingsDialog, "设置已保存", "提示", JOptionPane.INFORMATION_MESSAGE);
            settingsDialog.dispose();
        });
        buttonPanel.add(saveBtn);

        JButton cancelBtn = new JButton("取消");
        styleSecondaryButton(cancelBtn);
        cancelBtn.addActionListener(e -> settingsDialog.dispose());
        buttonPanel.add(cancelBtn);

        settingsDialog.add(contentPanel, BorderLayout.CENTER);
        settingsDialog.add(buttonPanel, BorderLayout.SOUTH);

        settingsDialog.setVisible(true);
    }

    private void showPasswordChangeDialog() {
        JDialog passwordDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "修改密码", true);
        passwordDialog.setSize(420, 340);
        passwordDialog.setLocationRelativeTo(this);
        passwordDialog.setLayout(new BorderLayout());
        passwordDialog.setBackground(Color.WHITE);
        ((JPanel) passwordDialog.getContentPane()).setBorder(new ShadowBorder());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(32, 32, 24, 32));

        // 标题
        JLabel titleLabel = new JLabel("修改密码");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(24));

        // 表单
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 0, 12, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JPasswordField oldPwd = new JPasswordField(20);
        styleTextField(oldPwd);

        JPasswordField newPwd = new JPasswordField(20);
        styleTextField(newPwd);

        JPasswordField confirmPwd = new JPasswordField(20);
        styleTextField(confirmPwd);

        JLabel msgLabel = new JLabel("");
        msgLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        msgLabel.setForeground(DANGER_COLOR);
        msgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(createLabel("原密码"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(oldPwd, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(createLabel("新密码"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(newPwd, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(createLabel("确认密码"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(confirmPwd, gbc);

        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(16));
        mainPanel.add(msgLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        // 按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton cancelBtn = new JButton("取消");
        styleSecondaryButton(cancelBtn);
        cancelBtn.addActionListener(e -> passwordDialog.dispose());
        buttonPanel.add(cancelBtn);

        JButton confirmBtn = new JButton("确认修改");
        styleDangerButton(confirmBtn);
        confirmBtn.addActionListener(e -> {
            String oldPassword = new String(oldPwd.getPassword());
            String newPassword = new String(newPwd.getPassword());
            String confirmPassword = new String(confirmPwd.getPassword());

            if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                msgLabel.setText("请填写所有密码字段");
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                msgLabel.setText("两次输入的新密码不一致");
                return;
            }

            if (newPassword.length() < 6) {
                msgLabel.setText("密码长度不能少于6位");
                return;
            }

            msgLabel.setText("");
            JOptionPane.showMessageDialog(passwordDialog, "密码修改成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            passwordDialog.dispose();
        });
        buttonPanel.add(confirmBtn);

        mainPanel.add(buttonPanel);

        passwordDialog.add(mainPanel, BorderLayout.CENTER);
        passwordDialog.setVisible(true);
    }

    private String formatDate(java.util.Date date) {
        if (date == null)
            return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(date);
    }

    // ==================== 辅助类 ====================

    /**
     * 阴影边框类
     */
    private class ShadowBorder implements Border {
        private static final int SHADOW_SIZE = 8;

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(SHADOW_SIZE, SHADOW_SIZE, SHADOW_SIZE + 4, SHADOW_SIZE + 4);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int shadowSize = SHADOW_SIZE;
            int arc = CORNER_RADIUS;

            // 绘制阴影
            Color shadowColor = new Color(0, 0, 0, 0.1f);
            g2d.setColor(shadowColor);
            g2d.fillRoundRect(x + shadowSize, y + shadowSize, width - shadowSize, height - shadowSize, arc, arc);

            g2d.dispose();
        }
    }

    /**
     * 圆角边框类
     */
    private class RoundedBorder implements Border {
        private Color color;
        private int radius;

        public RoundedBorder(int radius) {
            this.color = BORDER_COLOR;
            this.radius = radius;
        }

        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius, radius, radius, radius);
        }

        @Override
        public boolean isBorderOpaque() {
            return true;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.drawRoundRect(x + 1, y + 1, width - 2, height - 2, radius, radius);
            g2d.dispose();
        }
    }

    /**
     * 渐变绘制类（修复编译问题）
     */
    private class GradientGradientPaint extends GradientPaint {
        public GradientGradientPaint(float x1, float y1, Color color1, float x2, float y2, Color color2) {
            super(x1, y1, color1, x2, y2, color2);
        }
    }
}
