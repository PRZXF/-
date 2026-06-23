package com.office.shopping.controller;

import com.office.shopping.controller.ButtonStyle;
import com.office.shopping.model.ChinaProvinces;
import com.office.shopping.util.ActionLogger;
import com.office.shopping.dao.UserAvatarDAO;
import com.office.shopping.model.Address;
import com.office.shopping.model.User;
import com.office.shopping.model.UserAvatar;
import com.office.shopping.model.Order;
import com.office.shopping.model.OrderItem;
import com.office.shopping.model.UserCoupon;
import com.office.shopping.service.AddressService;
import com.office.shopping.service.FavoriteService;
import com.office.shopping.service.UserService;
import com.office.shopping.service.CouponService;
import com.office.shopping.service.UserCouponService;
import com.office.shopping.service.OrderService;
import com.office.shopping.service.ExceptionRecordService;
import com.office.shopping.model.Coupon;
import com.office.shopping.controller.AddressManageDialog;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseWheelEvent;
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
    private OrderService orderService = new OrderService();
    private FavoriteService favoriteService = new FavoriteService();

    private JPanel addressListPanel;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JLabel avatarLabel;
    private JScrollPane mainScrollPane; // 主滚动条引用

    private static final String AVATAR_DIR = "img/userimg/";

    // 配色方案
    private static final Color PRIMARY_COLOR = new Color(41, 105, 176);
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private static final Color DANGER_COLOR = new Color(220, 53, 69);
    private static final Color WARNING_COLOR = new Color(255, 193, 7);
    private static final Color BG_COLOR = new Color(245, 245, 245);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    private static final Color TEXT_SECONDARY = new Color(62, 68, 75);
    private static final Color TEXT_LIGHT = new Color(108, 117, 125);
    private static final Color BORDER_COLOR = new Color(206, 212, 218);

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
        // 主内容区
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BG_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 第一行：头像和个人信息一起
        contentPanel.add(createUserProfilePanel());
        contentPanel.add(Box.createVerticalStrut(20));

        // 第二行：我的收藏 + 我的优惠券（仅买家显示，并排显示）
        if (!"seller".equals(currentUser.getRole())) {
            JPanel buyerPanelsRow = new JPanel(new GridLayout(1, 2, 20, 0));
            buyerPanelsRow.setBackground(BG_COLOR);
            buyerPanelsRow.add(createFavoritesPanel());
            buyerPanelsRow.add(createCouponPanel());
            buyerPanelsRow.setPreferredSize(new Dimension(0, 150)); // 减少高度
            contentPanel.add(buyerPanelsRow);
            contentPanel.add(Box.createVerticalStrut(20));
        }

        // 第三行：我的钱包（仅买家显示）
        if (!"seller".equals(currentUser.getRole())) {
            contentPanel.add(createWalletPanel());
            contentPanel.add(Box.createVerticalStrut(20));
        }

        // 第四行：全场优惠券管理（仅卖家显示）
        if ("seller".equals(currentUser.getRole())) {
            contentPanel.add(createCouponPanel());
            contentPanel.add(Box.createVerticalStrut(20));
        }

        // 第五行：账单统计图表（仅卖家显示，显示该商家的销售数据）
        if ("seller".equals(currentUser.getRole())) {
            contentPanel.add(createSellerBillChartPanel());
            contentPanel.add(Box.createVerticalStrut(20));
        }

        // 第六行：修改密码（1/3宽度）+ 地址信息（2/3宽度）
        JPanel middleRowPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        middleRowPanel.setBackground(BG_COLOR);
        middleRowPanel.add(createPasswordPanel());
        middleRowPanel.add(createAddressPanel());
        contentPanel.add(middleRowPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // 如果是卖家，添加销售数据统计面板（最下面）
        if ("seller".equals(currentUser.getRole())) {
            contentPanel.add(createSalesStatsPanel());
        }

        // 添加滚动
        mainScrollPane = new JScrollPane(contentPanel);
        mainScrollPane.setBorder(null);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainScrollPane.getVerticalScrollBar().setBackground(BG_COLOR);
        mainScrollPane.getVerticalScrollBar().setBorder(null);
        add(mainScrollPane, BorderLayout.CENTER);
    }

    /**
     * 创建用户个人信息面板 - 头像和个人信息一起
     */
    private JPanel createUserProfilePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // 设置按钮
        JButton settingsBtn = new JButton("设置");
        settingsBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        settingsBtn.setBackground(PRIMARY_COLOR);
        settingsBtn.setForeground(Color.WHITE);
        settingsBtn.setBorder(null);
        settingsBtn.setPreferredSize(new Dimension(60, 25));
        settingsBtn.addActionListener(e -> showSettingsDialog());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(CARD_BG);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        btnPanel.add(settingsBtn);
        panel.add(btnPanel, BorderLayout.NORTH);

        // 主体：左头像右信息
        JPanel contentArea = new JPanel(new BorderLayout(20, 0));
        contentArea.setBackground(CARD_BG);
        contentArea.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // 左侧：头像区域
        JPanel avatarArea = new JPanel();
        avatarArea.setLayout(new BoxLayout(avatarArea, BoxLayout.Y_AXIS));
        avatarArea.setBackground(CARD_BG);

        avatarLabel = new JLabel();
        avatarLabel.setFont(new Font("微软雅黑", Font.BOLD, 48));
        avatarLabel.setForeground(TEXT_SECONDARY);
        avatarLabel.setPreferredSize(new Dimension(100, 100));
        avatarLabel.setMaximumSize(new Dimension(100, 100));
        avatarLabel.setHorizontalAlignment(JLabel.CENTER);
        avatarLabel.setVerticalAlignment(JLabel.CENTER);
        avatarLabel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        avatarLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        avatarLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                uploadAvatar();
            }
        });
        avatarArea.add(avatarLabel);
        avatarArea.add(Box.createVerticalStrut(8));

        JButton changeAvatarBtn = new JButton("更换头像");
        changeAvatarBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        changeAvatarBtn.setBackground(CARD_BG);
        changeAvatarBtn.setForeground(TEXT_SECONDARY);
        changeAvatarBtn.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        changeAvatarBtn.setPreferredSize(new Dimension(100, 25));
        changeAvatarBtn.setMaximumSize(new Dimension(100, 25));
        changeAvatarBtn.addActionListener(e -> uploadAvatar());
        avatarArea.add(changeAvatarBtn);

        contentArea.add(avatarArea, BorderLayout.WEST);

        // 右侧：用户信息
        JPanel infoArea = new JPanel(new BorderLayout());
        infoArea.setBackground(CARD_BG);

        // 基本信息
        JPanel basicInfo = new JPanel();
        basicInfo.setLayout(new BoxLayout(basicInfo, BoxLayout.Y_AXIS));
        basicInfo.setBackground(CARD_BG);

        JLabel usernameLabel = new JLabel(currentUser.getUsername());
        usernameLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        usernameLabel.setForeground(TEXT_PRIMARY);
        basicInfo.add(usernameLabel);
        basicInfo.add(Box.createVerticalStrut(8));

        JLabel idLabel = new JLabel("用户ID: " + currentUser.getId());
        idLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        idLabel.setForeground(TEXT_LIGHT);
        basicInfo.add(idLabel);
        basicInfo.add(Box.createVerticalStrut(12));

        infoArea.add(basicInfo, BorderLayout.WEST);

        // 编辑信息
        JPanel editInfo = new JPanel(new BorderLayout());
        editInfo.setBackground(CARD_BG);
        editInfo.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 10));

        // 根据角色显示不同标题
        String titleText = "seller".equals(currentUser.getRole()) ? "编辑门店信息" : "编辑个人信息";
        JLabel titleLabel = new JLabel(titleText);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        titleLabel.setForeground(TEXT_PRIMARY);
        editInfo.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 昵称
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel nameLabel = new JLabel("昵称");
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        nameLabel.setForeground(TEXT_SECONDARY);
        formPanel.add(nameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        nameField = new JTextField(currentUser.getName(), 15);
        styleTextField(nameField);
        formPanel.add(nameField, gbc);

        // 电话
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel phoneLabel = new JLabel("电话");
        phoneLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        phoneLabel.setForeground(TEXT_SECONDARY);
        formPanel.add(phoneLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        phoneField = new JTextField(currentUser.getPhone() != null ? currentUser.getPhone() : "", 15);
        styleTextField(phoneField);
        formPanel.add(phoneField, gbc);

        // 邮箱
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel emailLabel = new JLabel("邮箱");
        emailLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        emailLabel.setForeground(TEXT_SECONDARY);
        formPanel.add(emailLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        emailField = new JTextField(currentUser.getEmail() != null ? currentUser.getEmail() : "", 20);
        styleTextField(emailField);
        formPanel.add(emailField, gbc);

        editInfo.add(formPanel, BorderLayout.CENTER);

        // 保存按钮
        JButton saveBtn = new JButton("保存");
        saveBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        saveBtn.setBackground(PRIMARY_COLOR);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setBorder(null);
        saveBtn.setPreferredSize(new Dimension(60, 26));
        saveBtn.addActionListener(e -> saveProfile());

        JPanel saveBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        saveBtnPanel.setBackground(CARD_BG);
        saveBtnPanel.add(saveBtn);
        editInfo.add(saveBtnPanel, BorderLayout.SOUTH);

        infoArea.add(editInfo, BorderLayout.CENTER);

        contentArea.add(infoArea, BorderLayout.CENTER);

        panel.add(contentArea, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建修改密码面板 - 第二行左侧（1/3宽度）
     */
    private JPanel createPasswordPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // 标题
        JLabel title = new JLabel("修改密码");
        title.setFont(new Font("微软雅黑", Font.BOLD, 14));
        title.setForeground(TEXT_PRIMARY);
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(CARD_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15));
        titlePanel.add(title);
        panel.add(titlePanel, BorderLayout.NORTH);

        // 表单
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        formPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 原密码标签
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel oldLabel = new JLabel("原密码");
        oldLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        oldLabel.setForeground(TEXT_SECONDARY);
        formPanel.add(oldLabel, gbc);

        // 原密码输入框
        gbc.gridx = 1;
        gbc.weightx = 1;
        JPasswordField oldPwd = new JPasswordField(20);
        styleTextField(oldPwd);
        formPanel.add(oldPwd, gbc);

        // 新密码标签
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel newLabel = new JLabel("新密码");
        newLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        newLabel.setForeground(TEXT_SECONDARY);
        formPanel.add(newLabel, gbc);

        // 新密码输入框
        gbc.gridx = 1;
        gbc.weightx = 1;
        JPasswordField newPwd = new JPasswordField(20);
        styleTextField(newPwd);
        formPanel.add(newPwd, gbc);

        // 确认密码标签
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel confirmLabel = new JLabel("确认密码");
        confirmLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        confirmLabel.setForeground(TEXT_SECONDARY);
        formPanel.add(confirmLabel, gbc);

        // 确认密码输入框
        gbc.gridx = 1;
        gbc.weightx = 1;
        JPasswordField confirmPwd = new JPasswordField(20);
        styleTextField(confirmPwd);
        formPanel.add(confirmPwd, gbc);

        panel.add(formPanel, BorderLayout.CENTER);

        // 修改密码按钮
        JButton changeBtn = new JButton("修改密码");
        changeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        changeBtn.setBackground(WARNING_COLOR);
        changeBtn.setForeground(Color.WHITE);
        changeBtn.setBorder(null);
        changeBtn.setPreferredSize(new Dimension(90, 26));
        changeBtn.addActionListener(e -> {
            String oldPassword = new String(oldPwd.getPassword());
            String newPassword = new String(newPwd.getPassword());
            String confirmPassword = new String(confirmPwd.getPassword());

            if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写所有密码字段", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this, "两次输入的新密码不一致", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (newPassword.length() < 6) {
                JOptionPane.showMessageDialog(this, "密码长度不能少于6位", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this, "密码修改成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            oldPwd.setText("");
            newPwd.setText("");
            confirmPwd.setText("");
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(CARD_BG);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 12, 15));
        btnPanel.add(changeBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * 创建收货地址面板（买家）或门店地址面板（卖家）
     */
    private JPanel createAddressPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // 标题栏
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15));

        // 根据角色显示不同标题
        String addressTitle = "seller".equals(currentUser.getRole()) ? "门店地址" : "收货地址";
        JLabel title = new JLabel(addressTitle);
        title.setFont(new Font("微软雅黑", Font.BOLD, 14));
        title.setForeground(TEXT_PRIMARY);
        titlePanel.add(title, BorderLayout.WEST);

        JButton addBtn = new JButton("添加地址");
        addBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        addBtn.setBackground(PRIMARY_COLOR);
        addBtn.setForeground(Color.WHITE);
        addBtn.setBorder(null);
        addBtn.setPreferredSize(new Dimension(80, 25));
        addBtn.addActionListener(e -> showAddressManageDialog());
        titlePanel.add(addBtn, BorderLayout.EAST);

        panel.add(titlePanel, BorderLayout.NORTH);

        // 地址列表
        addressListPanel = new JPanel();
        addressListPanel.setLayout(new BoxLayout(addressListPanel, BoxLayout.Y_AXIS));
        addressListPanel.setBackground(CARD_BG);
        addressListPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        loadAddresses();

        JScrollPane scrollPane = new JScrollPane(addressListPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(0, 200));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        setupScrollWheelForwarding(scrollPane); // 设置滚动联动
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建优惠券面板 - 买家显示我的优惠券，卖家显示优惠券管理
     */
    private JPanel createCouponPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // 标题栏
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15));

        // 根据角色显示不同标题
        String titleText = "seller".equals(currentUser.getRole()) ? "全场优惠券管理" : "我的优惠券";
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("微软雅黑", Font.BOLD, 14));
        title.setForeground(TEXT_PRIMARY);
        titlePanel.add(title, BorderLayout.WEST);

        // 买家显示"查看全部"按钮，卖家显示"创建优惠券"按钮
        if ("seller".equals(currentUser.getRole())) {
            JButton createBtn = new JButton("创建优惠券");
            createBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            createBtn.setBackground(SUCCESS_COLOR);
            createBtn.setForeground(Color.WHITE);
            createBtn.setBorder(null);
            createBtn.setPreferredSize(new Dimension(100, 25));
            createBtn.addActionListener(e -> showCreateCouponDialog());
            titlePanel.add(createBtn, BorderLayout.EAST);
        } else {
            JButton viewAllBtn = new JButton("查看全部");
            viewAllBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            viewAllBtn.setBackground(PRIMARY_COLOR);
            viewAllBtn.setForeground(Color.WHITE);
            viewAllBtn.setBorder(null);
            viewAllBtn.setPreferredSize(new Dimension(80, 25));
            viewAllBtn.addActionListener(e -> showMyCouponsDialog());
            titlePanel.add(viewAllBtn, BorderLayout.EAST);
        }

        panel.add(titlePanel, BorderLayout.NORTH);

        // 内容区域
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 根据角色获取不同数据
        if ("seller".equals(currentUser.getRole())) {
            // 卖家：显示创建的优惠券列表
            List<Coupon> coupons = couponService.getCouponsBySellerId(currentUser.getId());

            if (coupons.isEmpty()) {
                JLabel emptyLabel1 = new JLabel("暂无全场优惠券");
                emptyLabel1.setFont(new Font("微软雅黑", Font.PLAIN, 13));
                emptyLabel1.setForeground(TEXT_LIGHT);
                emptyLabel1.setAlignmentX(Component.CENTER_ALIGNMENT);
                contentPanel.add(emptyLabel1);
                contentPanel.add(Box.createVerticalStrut(8));

                JLabel emptyLabel2 = new JLabel("暂无全场优惠券");
                emptyLabel2.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                emptyLabel2.setForeground(TEXT_LIGHT);
                emptyLabel2.setAlignmentX(Component.CENTER_ALIGNMENT);
                contentPanel.add(emptyLabel2);
            } else {
                for (Coupon coupon : coupons) {
                    contentPanel.add(createCouponItem(coupon));
                    contentPanel.add(Box.createVerticalStrut(10));
                }
            }
        } else {
            // 买家：显示优惠券统计信息
            List<UserCoupon> userCoupons = userCouponService.getUserCoupons(currentUser.getId());

            // 计算统计数据
            int totalCount = userCoupons.size();
            int availableCount = 0;
            int expiringSoonCount = 0;
            int expiredCount = 0;

            long threeDaysMillis = 3 * 24 * 60 * 60 * 1000L;
            long now = System.currentTimeMillis();

            for (UserCoupon uc : userCoupons) {
                Coupon coupon = couponService.getCouponById(uc.getCouponId());
                if (coupon == null)
                    continue;

                if ("used".equals(uc.getStatus()) || "expired".equals(uc.getStatus())) {
                    expiredCount++;
                } else if ("pending".equals(uc.getStatus()) || "not_active".equals(uc.getStatus())) {
                    // 检查是否即将过期（3天内）
                    if (coupon.getEndTime() != null) {
                        long endTime = coupon.getEndTime().getTime();
                        if (endTime - now <= threeDaysMillis && endTime > now) {
                            expiringSoonCount++;
                        } else if (endTime <= now) {
                            expiredCount++;
                        } else {
                            availableCount++;
                        }
                    } else {
                        availableCount++;
                    }
                } else {
                    availableCount++;
                }
            }

            // 添加统计卡片
            JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
            statsPanel.setBackground(CARD_BG);
            statsPanel.add(createCouponStatCard("总数", String.valueOf(totalCount), PRIMARY_COLOR));
            statsPanel.add(createCouponStatCard("可用", String.valueOf(availableCount), SUCCESS_COLOR));
            statsPanel.add(createCouponStatCard("即将过期", String.valueOf(expiringSoonCount), WARNING_COLOR));
            statsPanel.add(createCouponStatCard("已过期", String.valueOf(expiredCount), DANGER_COLOR));
            contentPanel.add(statsPanel);
        }

        // 添加滚动条
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(0, 250));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        setupScrollWheelForwarding(scrollPane); // 设置滚动联动
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建优惠券统计卡片
     */
    private JPanel createCouponStatCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(new Color(248, 249, 250));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 240), 1),
                BorderFactory.createEmptyBorder(12, 10, 12, 10)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        titleLabel.setForeground(TEXT_LIGHT);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        card.add(titleLabel, BorderLayout.NORTH);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);
        valueLabel.setHorizontalAlignment(JLabel.CENTER);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    /**
     * 显示我的优惠券对话框
     */
    private void showMyCouponsDialog() {
        MyCouponsDialog dialog = new MyCouponsDialog((JFrame) SwingUtilities.getWindowAncestor(this), currentUser);
        dialog.setVisible(true);
    }

    /**
     * 设置滚动联动：当内部滚动条到达边界时，将滚动事件转发给父级滚动条
     */
    private void setupScrollWheelForwarding(JScrollPane innerScrollPane) {
        innerScrollPane.addMouseWheelListener(e -> {
            // 获取内部滚动条的滚动状态
            JScrollBar innerBar = innerScrollPane.getVerticalScrollBar();
            int innerValue = innerBar.getValue();
            int innerMin = innerBar.getMinimum();
            int innerMax = innerBar.getMaximum() - innerBar.getVisibleAmount();
            int wheelRotation = e.getWheelRotation();

            // 判断内部滚动条是否到达边界
            boolean atTop = innerValue <= innerMin;
            boolean atBottom = innerValue >= innerMax;

            // 如果在边界且继续向边界方向滚动，则转发给父级
            boolean shouldForward = (atTop && wheelRotation < 0) || (atBottom && wheelRotation > 0);

            if (shouldForward && mainScrollPane != null) {
                // 获取主滚动条并调整其值
                JScrollBar mainBar = mainScrollPane.getVerticalScrollBar();
                int scrollAmount = wheelRotation * 50; // 根据滚动方向调整
                int newValue = Math.max(mainBar.getMinimum(),
                        Math.min(mainBar.getMaximum() - mainBar.getVisibleAmount(),
                                mainBar.getValue() + scrollAmount));
                mainBar.setValue(newValue);
                e.consume();
            }
        });
    }

    /**
     * 创建地址项
     */
    private JPanel createAddressItem(Address address) {
        JPanel item = new JPanel();
        item.setLayout(new BorderLayout(10, 0));
        item.setBackground(new Color(240, 245, 250));
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 240), 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(240, 245, 250));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topRow.setBackground(new Color(240, 245, 250));

        JLabel nameLabel = new JLabel(address.getReceiverName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nameLabel.setForeground(TEXT_PRIMARY);
        topRow.add(nameLabel);

        JLabel phoneLabel = new JLabel(address.getPhone());
        phoneLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        phoneLabel.setForeground(TEXT_SECONDARY);
        topRow.add(phoneLabel);

        if (address.isDefault()) {
            JLabel defaultLabel = new JLabel("默认");
            defaultLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
            defaultLabel.setBackground(SUCCESS_COLOR);
            defaultLabel.setForeground(Color.WHITE);
            defaultLabel.setOpaque(true);
            defaultLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            topRow.add(defaultLabel);
        }

        infoPanel.add(topRow);

        JLabel addressLabel = new JLabel(
                address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        addressLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        addressLabel.setForeground(TEXT_SECONDARY);
        infoPanel.add(addressLabel);

        JLabel phoneLabel2 = new JLabel("联系电话: " + address.getPhone());
        phoneLabel2.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        phoneLabel2.setForeground(TEXT_LIGHT);
        infoPanel.add(phoneLabel2);

        item.add(infoPanel, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(new Color(240, 245, 250));

        if (!address.isDefault()) {
            JButton defaultBtn = new JButton("设为默认");
            defaultBtn.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            defaultBtn.setBackground(PRIMARY_COLOR);
            defaultBtn.setForeground(Color.WHITE);
            defaultBtn.setBorder(null);
            defaultBtn.setPreferredSize(new Dimension(65, 23));
            defaultBtn.addActionListener(e -> setDefaultAddress(address.getId()));
            btnPanel.add(defaultBtn);
        }

        JButton deleteBtn = new JButton("删除");
        deleteBtn.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        deleteBtn.setBackground(DANGER_COLOR);
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setBorder(null);
        deleteBtn.setPreferredSize(new Dimension(50, 23));
        deleteBtn.addActionListener(e -> deleteAddress(address.getId()));
        btnPanel.add(deleteBtn);

        item.add(btnPanel, BorderLayout.EAST);

        return item;
    }

    /**
     * 创建优惠券项
     */
    private JPanel createCouponItem(Coupon coupon) {
        JPanel item = new JPanel();
        item.setLayout(new BorderLayout(15, 0));
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        // 左侧金额/折扣
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(248, 249, 250));

        JLabel amountLabel;
        if ("discount".equals(coupon.getType())) {
            int discountPercent = (int) (coupon.getDiscount() * 10);
            amountLabel = new JLabel(discountPercent + "折");
        } else {
            amountLabel = new JLabel("¥" + coupon.getCashAmount());
        }
        amountLabel.setFont(new Font("微软雅黑", Font.BOLD, 32));
        amountLabel.setForeground(DANGER_COLOR);
        leftPanel.add(amountLabel);

        JLabel conditionLabel = new JLabel(coupon.getMinAmount() <= 0 ? "无门槛" : "满" + coupon.getMinAmount() + "可用");
        conditionLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        conditionLabel.setForeground(TEXT_LIGHT);
        leftPanel.add(conditionLabel);

        item.add(leftPanel, BorderLayout.WEST);

        // 右侧信息
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(new Color(248, 249, 250));

        // 名称和类型
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        namePanel.setBackground(new Color(248, 249, 250));
        JLabel nameLabel = new JLabel(coupon.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nameLabel.setForeground(TEXT_PRIMARY);
        namePanel.add(nameLabel);

        JLabel typeLabel = new JLabel("(" + ("discount".equals(coupon.getType()) ? "折扣券" : "代金券") + ")");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        typeLabel.setForeground(TEXT_LIGHT);
        namePanel.add(typeLabel);
        rightPanel.add(namePanel);

        // 有效期
        JLabel dateLabel = new JLabel(
                "有效期: " + formatDate(coupon.getStartTime()) + " - " + formatDate(coupon.getEndTime()));
        dateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dateLabel.setForeground(TEXT_LIGHT);
        rightPanel.add(dateLabel);

        // 数量信息
        JPanel quantityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        quantityPanel.setBackground(new Color(248, 249, 250));
        JLabel totalLabel = new JLabel("发放: " + (coupon.getQuantity() == -1 ? "不限量" : coupon.getQuantity() + "张"));
        totalLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        totalLabel.setForeground(TEXT_LIGHT);
        quantityPanel.add(totalLabel);

        JLabel remainingLabel = new JLabel("剩余: " + coupon.getRemainingQuantity() + "张");
        remainingLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        remainingLabel.setForeground(coupon.getRemainingQuantity() > 0 ? TEXT_LIGHT : DANGER_COLOR);
        quantityPanel.add(remainingLabel);
        rightPanel.add(quantityPanel);

        // 领取限制
        JLabel limitLabel = new JLabel("领取限制: " + (coupon.getPerUserLimit() == 1 ? "每人限领1张" : "不限"));
        limitLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        limitLabel.setForeground(TEXT_LIGHT);
        rightPanel.add(limitLabel);

        item.add(rightPanel, BorderLayout.CENTER);

        // 操作按钮
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(new Color(248, 249, 250));

        JButton deleteBtn = new JButton("删除");
        deleteBtn.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        deleteBtn.setBackground(DANGER_COLOR);
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setBorder(null);
        deleteBtn.setPreferredSize(new Dimension(50, 23));
        deleteBtn.addActionListener(e -> deleteCoupon(coupon.getId()));
        btnPanel.add(deleteBtn);

        item.add(btnPanel, BorderLayout.EAST);

        return item;
    }

    /**
     * 样式化文本框
     */
    private void styleTextField(JTextField field) {
        field.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_PRIMARY);
        field.setPreferredSize(new Dimension(0, 26));
    }

    /**
     * 加载头像
     */
    private void loadAvatar() {
        UserAvatar avatar = userAvatarDAO.getAvatarByUserId(currentUser.getId());
        if (avatar != null && avatar.getAvatarPath() != null && !avatar.getAvatarPath().isEmpty()) {
            File avatarFile = new File(avatar.getAvatarPath());
            if (avatarFile.exists()) {
                ImageIcon icon = new ImageIcon(avatar.getAvatarPath());
                Image scaled = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                avatarLabel.setIcon(new ImageIcon(scaled));
                avatarLabel.setText("");
                return;
            }
        }
        // 默认显示用户名首字母
        String username = currentUser.getUsername();
        if (username != null && !username.isEmpty()) {
            avatarLabel.setText(username.substring(0, 1).toUpperCase());
        } else {
            avatarLabel.setText("?");
        }
    }

    /**
     * 上传头像
     */
    private void uploadAvatar() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter("图片文件", "jpg", "jpeg", "png", "gif"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            String newPath = AVATAR_DIR + System.currentTimeMillis() + "_" + selectedFile.getName();

            try {
                java.nio.file.Files.copy(selectedFile.toPath(), new java.io.File(newPath).toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                UserAvatar avatar = userAvatarDAO.getAvatarByUserId(currentUser.getId());
                if (avatar == null) {
                    avatar = new UserAvatar();
                    avatar.setUserId(currentUser.getId());
                }
                avatar.setAvatarPath(newPath);
                avatar.setFileSize((int) selectedFile.length());
                userAvatarDAO.addAvatar(avatar);

                loadAvatar();
                JOptionPane.showMessageDialog(this, "头像上传成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "头像上传失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 保存个人信息
     */
    private void saveProfile() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        // 验证输入
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入姓名", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 验证邮箱格式
        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "请输入有效的邮箱地址", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 验证手机号格式
        if (!phone.isEmpty() && !phone.matches("^1[3-9]\\d{9}$")) {
            JOptionPane.showMessageDialog(this, "请输入有效的手机号码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 更新用户对象
        currentUser.setName(name);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);

        // 保存到数据库
        boolean success = userService.updateUser(currentUser);

        if (success) {
            String successMsg = "seller".equals(currentUser.getRole()) ? "门店信息更新成功！" : "个人信息更新成功！";
            JOptionPane.showMessageDialog(this, successMsg, "提示", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "保存失败，请稍后重试", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 加载地址
     */
    private void loadAddresses() {
        addressListPanel.removeAll();

        List<Address> addresses = addressService.getAddressesByUserId(currentUser.getId());

        if (addresses.isEmpty()) {
            String emptyText = "seller".equals(currentUser.getRole()) ? "暂无门店地址，请添加" : "暂无收货地址，请添加";
            JLabel emptyLabel = new JLabel(emptyText);
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            emptyLabel.setForeground(TEXT_LIGHT);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            addressListPanel.add(emptyLabel);
        } else {
            for (Address address : addresses) {
                addressListPanel.add(createAddressItem(address));
                addressListPanel.add(Box.createVerticalStrut(8));
            }
        }

        addressListPanel.revalidate();
        addressListPanel.repaint();
    }

    /**
     * 设置默认地址
     */
    private void setDefaultAddress(int addressId) {
        addressService.setDefaultAddress(currentUser.getId(), addressId);
        JOptionPane.showMessageDialog(this, "已设为默认地址", "提示", JOptionPane.INFORMATION_MESSAGE);
        loadAddresses();
    }

    /**
     * 删除地址
     */
    private void deleteAddress(int addressId) {
        int result = JOptionPane.showConfirmDialog(this, "确定要删除该地址吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            addressService.deleteAddress(addressId);
            JOptionPane.showMessageDialog(this, "地址已删除", "提示", JOptionPane.INFORMATION_MESSAGE);
            loadAddresses();
        }
    }

    /**
     * 删除优惠券
     */
    private void deleteCoupon(int couponId) {
        int result = JOptionPane.showConfirmDialog(this, "确定要删除该优惠券吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            couponService.deleteCoupon(couponId);
            JOptionPane.showMessageDialog(this, "优惠券已删除", "提示", JOptionPane.INFORMATION_MESSAGE);
            initUI();
        }
    }

    /**
     * 显示设置对话框
     */
    private void showSettingsDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "设置", true);
        dialog.setSize(500, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(245, 245, 245));

        // 选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 账户设置面板
        JPanel accountPanel = new JPanel();
        accountPanel.setLayout(new BoxLayout(accountPanel, BoxLayout.Y_AXIS));
        accountPanel.setBackground(Color.WHITE);
        accountPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel accountTitle = new JLabel("账户设置");
        accountTitle.setFont(new Font("微软雅黑", Font.BOLD, 16));
        accountTitle.setForeground(TEXT_PRIMARY);
        accountPanel.add(accountTitle);
        accountPanel.add(Box.createVerticalStrut(20));

        JButton logoutBtn = new JButton("退出登录");
        logoutBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        logoutBtn.setBackground(DANGER_COLOR);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBorder(null);
        logoutBtn.setPreferredSize(new Dimension(120, 35));
        logoutBtn.addActionListener(e -> {
            dialog.dispose();
            mainController.logout();
        });
        accountPanel.add(logoutBtn);

        tabbedPane.addTab("账户设置", accountPanel);

        // 申请面板（仅卖家显示）
        if ("seller".equals(currentUser.getRole())) {
            JPanel applyPanel = new JPanel();
            applyPanel.setLayout(new BoxLayout(applyPanel, BoxLayout.Y_AXIS));
            applyPanel.setBackground(Color.WHITE);
            applyPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            JLabel applyTitle = new JLabel("申请管理");
            applyTitle.setFont(new Font("微软雅黑", Font.BOLD, 16));
            applyTitle.setForeground(TEXT_PRIMARY);
            applyPanel.add(applyTitle);
            applyPanel.add(Box.createVerticalStrut(20));

            // 申请类型选择
            JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            typePanel.setBackground(Color.WHITE);
            JLabel typeLabel = new JLabel("申请类型：");
            typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            typeLabel.setForeground(TEXT_SECONDARY);
            typePanel.add(typeLabel);

            String[] applyTypes = { "申请审核", "申请解封", "申请升级", "其他申请" };
            JComboBox<String> typeCombo = new JComboBox<>(applyTypes);
            typeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            typeCombo.setPreferredSize(new Dimension(150, 28));
            typePanel.add(typeCombo);
            applyPanel.add(typePanel);
            applyPanel.add(Box.createVerticalStrut(15));

            // 申请原因
            JPanel reasonPanel = new JPanel(new BorderLayout());
            reasonPanel.setBackground(Color.WHITE);
            JLabel reasonLabel = new JLabel("申请原因：");
            reasonLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            reasonLabel.setForeground(TEXT_SECONDARY);
            reasonPanel.add(reasonLabel, BorderLayout.NORTH);

            JTextField reasonField = new JTextField();
            reasonField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            reasonField.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            reasonField.setPreferredSize(new Dimension(0, 32));
            reasonPanel.add(reasonField, BorderLayout.CENTER);
            applyPanel.add(reasonPanel);
            applyPanel.add(Box.createVerticalStrut(15));

            // 相关图片
            JPanel imagePanel = new JPanel(new BorderLayout());
            imagePanel.setBackground(Color.WHITE);
            JLabel imageLabel = new JLabel("相关图片：");
            imageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            imageLabel.setForeground(TEXT_SECONDARY);
            imagePanel.add(imageLabel, BorderLayout.NORTH);

            JPanel imageBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            imageBtnPanel.setBackground(Color.WHITE);
            JButton uploadImageBtn = new JButton("上传图片");
            uploadImageBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            uploadImageBtn.setBackground(PRIMARY_COLOR);
            uploadImageBtn.setForeground(Color.WHITE);
            uploadImageBtn.setBorder(null);
            uploadImageBtn.setPreferredSize(new Dimension(80, 26));
            imageBtnPanel.add(uploadImageBtn);
            imageBtnPanel.add(new JLabel("（支持JPG、PNG格式）"));
            imagePanel.add(imageBtnPanel, BorderLayout.CENTER);
            applyPanel.add(imagePanel);
            applyPanel.add(Box.createVerticalStrut(15));

            // 补充说明
            JPanel descPanel = new JPanel(new BorderLayout());
            descPanel.setBackground(Color.WHITE);
            JLabel descLabel = new JLabel("补充说明：");
            descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            descLabel.setForeground(TEXT_SECONDARY);
            descPanel.add(descLabel, BorderLayout.NORTH);

            JTextArea descArea = new JTextArea();
            descArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            descArea.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            descArea.setLineWrap(true);
            descArea.setRows(5);
            descArea.setPreferredSize(new Dimension(0, 100));
            JScrollPane descScroll = new JScrollPane(descArea);
            descScroll.setBorder(null);
            descPanel.add(descScroll, BorderLayout.CENTER);
            applyPanel.add(descPanel);
            applyPanel.add(Box.createVerticalStrut(20));

            // 提交按钮
            JButton submitBtn = new JButton("提交申请");
            submitBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
            submitBtn.setBackground(SUCCESS_COLOR);
            submitBtn.setForeground(Color.WHITE);
            submitBtn.setBorder(null);
            submitBtn.setPreferredSize(new Dimension(120, 35));
            submitBtn.addActionListener(e -> {
                String applyType = (String) typeCombo.getSelectedItem();
                String reason = reasonField.getText().trim();
                String desc = descArea.getText().trim();

                if (reason.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请填写申请原因", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 将申请记录保存到异常表
                ExceptionRecordService exceptionService = new ExceptionRecordService();
                String fullReason = "申请类型：" + applyType + "\n申请原因：" + reason + "\n补充说明：" + desc;
                boolean success = exceptionService.createExceptionRecord(applyType, null, null, currentUser.getId(),
                        null, fullReason);

                if (success) {
                    // 记录申请日志
                    String afterData = String.format("申请类型:%s,申请原因:%s,补充说明:%s", applyType, reason, desc);
                    ActionLogger.logButtonAction(currentUser, "提交申请", true, "无", afterData);

                    JOptionPane.showMessageDialog(dialog, "申请提交成功！管理员将在24小时内处理您的申请。", "提示",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "申请提交失败，请重试", "提示",
                            JOptionPane.ERROR_MESSAGE);
                }
            });
            applyPanel.add(submitBtn);

            tabbedPane.addTab("申请管理", applyPanel);
        }

        dialog.add(tabbedPane, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    /**
     * 显示地址管理对话框
     */
    private void showAddressManageDialog() {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        AddressManageDialog dialog = new AddressManageDialog(parentFrame, currentUser);
        dialog.setVisible(true);
        loadAddresses();
    }

    /**
     * 显示创建优惠券对话框
     */
    private void showCreateCouponDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "创建优惠券", true);
        dialog.setSize(450, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 优惠券名称
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        namePanel.add(new JLabel("优惠券名称："));
        JTextField nameField = new JTextField(20);
        namePanel.add(nameField);
        mainPanel.add(namePanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // 优惠券类型
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typePanel.add(new JLabel("优惠券类型："));
        JComboBox<String> typeCombo = new JComboBox<>(new String[] { "代金券", "折扣券" });
        typePanel.add(typeCombo);
        mainPanel.add(typePanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // 金额/折扣
        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        valuePanel.add(new JLabel("金额/折扣："));
        JTextField valueField = new JTextField(10);
        valuePanel.add(valueField);
        JLabel valueLabel = new JLabel("元");
        valuePanel.add(valueLabel);
        mainPanel.add(valuePanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // 最低消费金额
        JPanel minPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        minPanel.add(new JLabel("最低消费："));
        JTextField minField = new JTextField(10);
        minPanel.add(minField);
        minPanel.add(new JLabel("元"));
        mainPanel.add(minPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // 发放数量
        JPanel quantityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        quantityPanel.add(new JLabel("发放数量："));
        JTextField quantityField = new JTextField(10);
        quantityPanel.add(quantityField);
        quantityPanel.add(new JLabel("张"));
        JCheckBox unlimitedCheckBox = new JCheckBox("不限量");
        quantityPanel.add(unlimitedCheckBox);
        mainPanel.add(quantityPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // 每人限领
        JPanel perUserPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        perUserPanel.add(new JLabel("领取限制："));
        JCheckBox perUserLimitCheckBox = new JCheckBox("每个用户只能领取一张");
        perUserPanel.add(perUserLimitCheckBox);
        mainPanel.add(perUserPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // 开始时间
        JPanel startPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        startPanel.add(new JLabel("开始时间："));
        JTextField startField = new JTextField(15);
        startField.setText(java.time.LocalDate.now().toString());
        startPanel.add(startField);
        mainPanel.add(startPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // 结束时间
        JPanel endPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        endPanel.add(new JLabel("结束时间："));
        JTextField endField = new JTextField(15);
        endField.setText(java.time.LocalDate.now().plusDays(30).toString());
        endPanel.add(endField);
        mainPanel.add(endPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // 类型切换时更新标签
        typeCombo.addActionListener(e -> {
            if ("代金券".equals(typeCombo.getSelectedItem())) {
                valueLabel.setText("元");
            } else {
                valueLabel.setText("折（如8表示8折）");
            }
        });

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton okButton = new JButton("创建");
        JButton cancelButton = new JButton("取消");

        okButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入优惠券名称", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double value = Double.parseDouble(valueField.getText().trim());

                // 最低消费金额验证
                String minAmountStr = minField.getText().trim();
                if (minAmountStr.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请输入最低消费金额", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double minAmount;
                try {
                    minAmount = Double.parseDouble(minAmountStr);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "最低消费金额必须是有效数字", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (minAmount < 0) {
                    JOptionPane.showMessageDialog(dialog, "最低消费金额不能低于0", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 处理不限量选项
                int quantity;
                if (unlimitedCheckBox.isSelected()) {
                    quantity = -1; // 使用-1表示不限量
                } else {
                    quantity = Integer.parseInt(quantityField.getText().trim());
                    if (quantity <= 0) {
                        JOptionPane.showMessageDialog(dialog, "发放数量必须大于0", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                java.util.Date startTime = sdf.parse(startField.getText().trim());
                java.util.Date endTime = sdf.parse(endField.getText().trim());

                // 个人中心只能创建全场优惠券，productId始终为0
                int productId = 0;

                // 设置每人限领数量（1表示每人只能领一张，0表示不限）
                int perUserLimit = perUserLimitCheckBox.isSelected() ? 1 : 0;

                int result;
                if ("代金券".equals(typeCombo.getSelectedItem())) {
                    result = couponService.createCashCoupon(currentUser.getId(), name, value, minAmount, quantity,
                            startTime, endTime, productId, perUserLimit);
                } else {
                    double discount = value / 10; // 用户输入8表示8折，需要转换为0.8
                    result = couponService.createDiscountCoupon(currentUser.getId(), name, discount, minAmount,
                            quantity,
                            startTime, endTime, productId, perUserLimit);
                }

                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "优惠券创建成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    // 刷新优惠券列表
                    refreshCouponPanel();
                } else {
                    JOptionPane.showMessageDialog(dialog, "优惠券创建失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入正确的数字格式", "错误", JOptionPane.ERROR_MESSAGE);
            } catch (java.text.ParseException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入正确的日期格式（yyyy-MM-dd）", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    /**
     * 刷新优惠券面板
     */
    private void refreshCouponPanel() {
        // 通过mainController刷新个人中心页面
        if (mainController != null) {
            mainController.showProfilePanel();
        }
    }

    /**
     * 格式化日期
     */
    private String formatDate(java.util.Date date) {
        if (date == null)
            return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(date);
    }

    /**
     * 创建销售数据统计面板
     */
    private JPanel createSalesStatsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // 标题栏
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(CARD_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15));

        JLabel title = new JLabel("销售数据统计");
        title.setFont(new Font("微软雅黑", Font.BOLD, 14));
        title.setForeground(TEXT_PRIMARY);
        titlePanel.add(title);

        panel.add(titlePanel, BorderLayout.NORTH);

        // 主内容区
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(CARD_BG);
        mainContent.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        // 获取订单数据
        List<Order> orders = orderService.getOrdersBySellerId(currentUser.getId());

        // 计算统计数据
        double totalSales = 0;
        int totalOrders = orders.size();
        int completedOrders = 0;
        int pendingOrders = 0;
        int cancelledOrders = 0;
        double todaySales = 0;

        java.util.Date today = new java.util.Date();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        String todayStr = sdf.format(today);

        for (Order order : orders) {
            totalSales += order.getTotalAmount();

            if ("已完成".equals(order.getStatus())) {
                completedOrders++;
            } else if ("待支付".equals(order.getStatus()) || "待发货".equals(order.getStatus())) {
                pendingOrders++;
            } else if ("已取消".equals(order.getStatus())) {
                cancelledOrders++;
            }

            if (order.getOrderDate() != null && sdf.format(order.getOrderDate()).equals(todayStr)) {
                todaySales += order.getTotalAmount();
            }
        }

        // 添加统计卡片
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBackground(CARD_BG);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        statsPanel.add(createStatCard("总销售额", "¥" + String.format("%.2f", totalSales), PRIMARY_COLOR));
        statsPanel.add(createStatCard("今日销售额", "¥" + String.format("%.2f", todaySales), SUCCESS_COLOR));
        statsPanel.add(createStatCard("订单总数", String.valueOf(totalOrders), new Color(102, 126, 234)));
        statsPanel.add(createStatCard("已完成", String.valueOf(completedOrders), SUCCESS_COLOR));
        statsPanel.add(createStatCard("待处理", String.valueOf(pendingOrders), WARNING_COLOR));
        statsPanel.add(createStatCard("已取消", String.valueOf(cancelledOrders), DANGER_COLOR));

        mainContent.add(statsPanel);
        mainContent.add(Box.createVerticalStrut(20));

        // 添加图表区
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        chartsPanel.setBackground(CARD_BG);
        chartsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        // 月销售额折线图
        chartsPanel.add(createLineChartPanel(orders));

        // 商品分类饼图
        chartsPanel.add(createPieChartPanel(orders));

        mainContent.add(chartsPanel);

        panel.add(mainContent, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建我的收藏面板
     */
    private JPanel createFavoritesPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // 标题栏
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15));

        JLabel title = new JLabel("我的收藏");
        title.setFont(new Font("微软雅黑", Font.BOLD, 14));
        title.setForeground(TEXT_PRIMARY);
        titlePanel.add(title, BorderLayout.WEST);

        // 两个按钮：我收藏的商品 和 我收藏的店铺
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(CARD_BG);

        JButton productBtn = new JButton("我收藏的商品");
        productBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        productBtn.setBackground(PRIMARY_COLOR);
        productBtn.setForeground(Color.WHITE);
        productBtn.setBorder(null);
        productBtn.setPreferredSize(new Dimension(100, 25));
        productBtn.addActionListener(e -> showMyFavoritesDialog("product"));
        btnPanel.add(productBtn);

        JButton shopBtn = new JButton("我收藏的店铺");
        shopBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        shopBtn.setBackground(new Color(126, 87, 194)); // 紫色
        shopBtn.setForeground(Color.WHITE);
        shopBtn.setBorder(null);
        shopBtn.setPreferredSize(new Dimension(100, 25));
        shopBtn.addActionListener(e -> showMyFavoritesDialog("shop"));
        btnPanel.add(shopBtn);

        titlePanel.add(btnPanel, BorderLayout.EAST);
        panel.add(titlePanel, BorderLayout.NORTH);

        // 收藏数量信息 - 显示商品收藏和店铺收藏数量
        int productCount = favoriteService.getUserProductFavoriteCount(currentUser.getId());
        int shopCount = favoriteService.getUserShopFavoriteCount(currentUser.getId());

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        infoPanel.setBackground(CARD_BG);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));

        JLabel productLabel = new JLabel("商品收藏: " + productCount + " 件");
        productLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        productLabel.setForeground(TEXT_SECONDARY);
        infoPanel.add(productLabel);

        JLabel shopLabel = new JLabel("店铺收藏: " + shopCount + " 家");
        shopLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        shopLabel.setForeground(TEXT_SECONDARY);
        infoPanel.add(shopLabel);

        panel.add(infoPanel, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 显示我的收藏对话框
     */
    private void showMyFavoritesDialog() {
        MyFavoritesDialog dialog = new MyFavoritesDialog((JFrame) SwingUtilities.getWindowAncestor(this), currentUser);
        dialog.setVisible(true);
    }

    /**
     * 显示我的收藏对话框（支持筛选类型）
     * 
     * @param type 收藏类型：product（商品收藏）、shop（店铺收藏）、null（全部）
     */
    private void showMyFavoritesDialog(String type) {
        MyFavoritesDialog dialog = new MyFavoritesDialog((JFrame) SwingUtilities.getWindowAncestor(this), currentUser,
                type);
        dialog.setVisible(true);
    }

    /**
     * 创建我的钱包面板
     */
    private JPanel createWalletPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // 标题栏
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15));

        JLabel title = new JLabel("我的钱包");
        title.setFont(new Font("微软雅黑", Font.BOLD, 14));
        title.setForeground(TEXT_PRIMARY);
        titlePanel.add(title, BorderLayout.WEST);

        // 积分商城按钮
        JButton mallBtn = new JButton("积分商城");
        mallBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        mallBtn.setBackground(new Color(255, 193, 7));
        mallBtn.setForeground(new Color(139, 90, 43));
        mallBtn.setBorder(null);
        mallBtn.setPreferredSize(new Dimension(70, 25));
        mallBtn.addActionListener(e -> showPointMallDialog());
        titlePanel.add(mallBtn, BorderLayout.EAST);

        panel.add(titlePanel, BorderLayout.NORTH);

        // 内容区域：积分 + 银行卡
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.X_AXIS));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 积分卡片
        JPanel pointsCard = new JPanel();
        pointsCard.setLayout(new BorderLayout());
        pointsCard.setBackground(new Color(245, 247, 250));
        pointsCard.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        pointsCard.setPreferredSize(new Dimension(200, 100));

        JLabel pointsLabel = new JLabel("我的积分");
        pointsLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        pointsLabel.setForeground(TEXT_SECONDARY);
        pointsCard.add(pointsLabel, BorderLayout.NORTH);

        JLabel pointsValue = new JLabel(String.valueOf(currentUser.getPoints()));
        pointsValue.setFont(new Font("微软雅黑", Font.BOLD, 24));
        pointsValue.setForeground(PRIMARY_COLOR);
        pointsCard.add(pointsValue, BorderLayout.CENTER);

        JLabel pointsHint = new JLabel("可抵扣金额");
        pointsHint.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        pointsHint.setForeground(TEXT_LIGHT);
        pointsCard.add(pointsHint, BorderLayout.SOUTH);

        contentPanel.add(pointsCard);
        contentPanel.add(Box.createHorizontalStrut(20));

        // 银行卡卡片
        JPanel bankCard = new JPanel();
        bankCard.setLayout(new BorderLayout());
        bankCard.setBackground(new Color(245, 247, 250));
        bankCard.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        bankCard.setPreferredSize(new Dimension(200, 100));

        JLabel bankLabel = new JLabel("绑定银行卡");
        bankLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        bankLabel.setForeground(TEXT_SECONDARY);
        bankCard.add(bankLabel, BorderLayout.NORTH);

        // 获取用户银行卡数量
        int bankCardCount = userCouponService.getUserCoupons(currentUser.getId()).size(); // TODO: 后续添加银行卡Service

        JLabel bankValue = new JLabel(bankCardCount + " 张");
        bankValue.setFont(new Font("微软雅黑", Font.BOLD, 24));
        bankValue.setForeground(new Color(34, 139, 34)); // 绿色
        bankCard.add(bankValue, BorderLayout.CENTER);

        JLabel bankHint = new JLabel("安全支付");
        bankHint.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        bankHint.setForeground(TEXT_LIGHT);
        bankCard.add(bankHint, BorderLayout.SOUTH);

        contentPanel.add(bankCard);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 显示积分商城对话框
     */
    private void showPointMallDialog() {
        PointMallDialog dialog = new PointMallDialog((JFrame) SwingUtilities.getWindowAncestor(this), currentUser);
        dialog.setVisible(true);
    }

    /**
     * 创建统计卡片
     */
    private JPanel createStatCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(new Color(248, 249, 250));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 240), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        // 标题
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        titleLabel.setForeground(TEXT_LIGHT);
        card.add(titleLabel, BorderLayout.NORTH);

        // 数值
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        valueLabel.setForeground(accentColor);
        card.add(valueLabel, BorderLayout.CENTER);

        // 装饰性底条
        JPanel bottomBar = new JPanel();
        bottomBar.setBackground(accentColor);
        bottomBar.setPreferredSize(new Dimension(0, 3));
        card.add(bottomBar, BorderLayout.SOUTH);

        return card;
    }

    /**
     * 创建月销售额折线图面板
     */
    private JPanel createLineChartPanel(List<Order> orders) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 240), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        // 标题
        JLabel titleLabel = new JLabel("月销售额统计");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 13));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        panel.add(titleLabel, BorderLayout.NORTH);

        // 计算近6个月的销售额
        java.util.Calendar cal = java.util.Calendar.getInstance();
        java.text.SimpleDateFormat monthFormat = new java.text.SimpleDateFormat("yyyy-MM");

        // 初始化近6个月的数据
        double[] monthlySales = new double[6];
        String[] monthLabels = new String[6];

        for (int i = 5; i >= 0; i--) {
            cal.add(java.util.Calendar.MONTH, -1);
            monthLabels[5 - i] = monthFormat.format(cal.getTime());
        }

        // 统计每个月的销售额
        for (Order order : orders) {
            if (order.getOrderDate() != null) {
                String orderMonth = monthFormat.format(order.getOrderDate());
                for (int i = 0; i < 6; i++) {
                    if (orderMonth.equals(monthLabels[i])) {
                        monthlySales[i] += order.getTotalAmount();
                        break;
                    }
                }
            }
        }

        // 图表组件
        LineChartComponent chart = new LineChartComponent(monthLabels, monthlySales);
        chart.setPreferredSize(new Dimension(0, 230));
        panel.add(chart, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建商品分类饼图面板
     */
    private JPanel createPieChartPanel(List<Order> orders) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 240), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        // 标题
        JLabel titleLabel = new JLabel("商品分类销售占比");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 13));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        panel.add(titleLabel, BorderLayout.NORTH);

        // 统计每个分类的销售额
        java.util.Map<String, Double> categorySales = new java.util.HashMap<>();

        for (Order order : orders) {
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    if (item.getProduct() != null) {
                        String category = item.getProduct().getCategory();
                        if (category == null || category.isEmpty()) {
                            category = "其他";
                        }
                        double amount = item.getPrice() * item.getQuantity();
                        categorySales.put(category, categorySales.getOrDefault(category, 0.0) + amount);
                    }
                }
            }
        }

        // 图表组件
        PieChartComponent chart = new PieChartComponent(categorySales);
        chart.setPreferredSize(new Dimension(0, 230));
        panel.add(chart, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 折线图组件
     */
    private class LineChartComponent extends JComponent {
        private String[] labels;
        private double[] values;
        private Color[] colors = {
                new Color(66, 133, 244), new Color(52, 168, 83), new Color(234, 67, 53),
                new Color(251, 188, 5), new Color(156, 39, 176), new Color(0, 188, 212)
        };

        public LineChartComponent(String[] labels, double[] values) {
            this.labels = labels;
            this.values = values;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padding = 40;
            int chartWidth = width - padding * 2;
            int chartHeight = height - padding * 2;

            // 绘制背景
            g2d.setColor(new Color(248, 249, 250));
            g2d.fillRect(0, 0, width, height);

            // 找出最大值
            double maxValue = 0;
            for (double v : values) {
                if (v > maxValue)
                    maxValue = v;
            }
            if (maxValue == 0)
                maxValue = 1;

            // 绘制网格线
            g2d.setColor(new Color(220, 230, 240));
            g2d.setStroke(
                    new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] { 4f, 4f }, 0f));
            for (int i = 0; i <= 4; i++) {
                int y = padding + (chartHeight * i / 4);
                g2d.drawLine(padding, y, padding + chartWidth, y);
            }

            // 绘制坐标轴
            g2d.setColor(new Color(150, 150, 150));
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawLine(padding, padding, padding, padding + chartHeight);
            g2d.drawLine(padding, padding + chartHeight, padding + chartWidth, padding + chartHeight);

            // 计算点的位置
            int[] xPoints = new int[labels.length];
            int[] yPoints = new int[labels.length];
            int xStep = chartWidth / (labels.length - 1);

            for (int i = 0; i < labels.length; i++) {
                xPoints[i] = padding + i * xStep;
                yPoints[i] = padding + chartHeight - (int) (values[i] / maxValue * chartHeight);
            }

            // 绘制折线
            g2d.setColor(new Color(66, 133, 244));
            g2d.setStroke(new BasicStroke(2.5f));
            for (int i = 0; i < labels.length - 1; i++) {
                g2d.drawLine(xPoints[i], yPoints[i], xPoints[i + 1], yPoints[i + 1]);
            }

            // 绘制数据点和填充区域
            g2d.setColor(new Color(66, 133, 244, 30));
            int[] polyX = new int[labels.length + 2];
            int[] polyY = new int[labels.length + 2];
            polyX[0] = xPoints[0];
            polyY[0] = padding + chartHeight;
            for (int i = 0; i < labels.length; i++) {
                polyX[i + 1] = xPoints[i];
                polyY[i + 1] = yPoints[i];
            }
            polyX[labels.length + 1] = xPoints[labels.length - 1];
            polyY[labels.length + 1] = padding + chartHeight;
            g2d.fillPolygon(polyX, polyY, polyX.length);

            // 绘制数据点
            for (int i = 0; i < labels.length; i++) {
                g2d.setColor(new Color(66, 133, 244));
                g2d.fillOval(xPoints[i] - 5, yPoints[i] - 5, 10, 10);
                g2d.setColor(Color.WHITE);
                g2d.fillOval(xPoints[i] - 3, yPoints[i] - 3, 6, 6);
            }

            // 绘制标签
            g2d.setColor(new Color(100, 100, 100));
            g2d.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            for (int i = 0; i < labels.length; i++) {
                String monthLabel = labels[i].substring(5); // 只显示月份
                g2d.drawString(monthLabel, xPoints[i] - 10, padding + chartHeight + 20);
                g2d.drawString(String.format("¥%.0f", values[i]), xPoints[i] - 15, yPoints[i] - 10);
            }
        }
    }

    /**
     * 饼图组件
     */
    private class PieChartComponent extends JComponent {
        private java.util.Map<String, Double> data;
        private Color[] colors = {
                new Color(66, 133, 244), new Color(52, 168, 83), new Color(234, 67, 53),
                new Color(251, 188, 5), new Color(156, 39, 176), new Color(0, 188, 212),
                new Color(139, 69, 19), new Color(255, 105, 180)
        };

        public PieChartComponent(java.util.Map<String, Double> data) {
            this.data = data;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2 - 40;
            int centerY = height / 2;
            int radius = Math.min(width, height) / 3;

            // 计算总值
            double total = 0;
            for (double v : data.values()) {
                total += v;
            }

            if (total == 0) {
                g2d.setColor(new Color(180, 180, 180));
                g2d.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                g2d.drawString("暂无数据", centerX - 30, centerY);
                return;
            }

            // 绘制饼图
            double startAngle = 0;
            int colorIndex = 0;
            java.util.List<String> keys = new java.util.ArrayList<>(data.keySet());

            for (String key : keys) {
                double value = data.get(key);
                double angle = 360 * value / total;

                g2d.setColor(colors[colorIndex % colors.length]);
                g2d.fillArc(centerX - radius, centerY - radius, radius * 2, radius * 2,
                        (int) startAngle, (int) angle);

                startAngle += angle;
                colorIndex++;
            }

            // 绘制边框
            g2d.setColor(new Color(200, 200, 200));
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

            // 绘制图例
            g2d.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            int legendX = centerX + radius + 20;
            int legendY = centerY - (keys.size() * 15) / 2;
            colorIndex = 0;

            for (String key : keys) {
                double value = data.get(key);
                double percentage = (value / total) * 100;

                g2d.setColor(colors[colorIndex % colors.length]);
                g2d.fillRect(legendX, legendY, 12, 12);

                g2d.setColor(new Color(80, 80, 80));
                g2d.drawRect(legendX, legendY, 12, 12);
                g2d.drawString(key + " " + String.format("%.1f%%", percentage), legendX + 18, legendY + 10);

                legendY += 20;
                colorIndex++;
            }
        }
    }

    /**
     * 创建卖家账单统计图表面板
     */
    private JPanel createSellerBillChartPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                "销售统计"));
        panel.setPreferredSize(new Dimension(0, 480));

        // 时间粒度选择标签
        JLabel typeLabel = new JLabel("时间粒度:");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        typeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 5));

        // 账单滑动导航栏动画状态
        final double[] billTabCurrentX = { 140.0 }; // 使用数组以便在匿名内部类中访问
        final double[] billTabTargetX = { 140.0 };
        final Timer[] billTabAnimator = { null };
        final int[] billSelectedTab = { 2 };
        final int billTabWidth = 70;

        // 创建账单图表（传入当前商家的sellerId）
        final BillChartPanel[] billChartPanelRef = { new BillChartPanel("day", currentUser.getId()) };

        // 创建时间粒度滑动导航栏
        JPanel billTabBar = new JPanel() {
            private final Color selectedColor = new Color(230, 126, 34);
            private final Color unselectedColor = new Color(200, 200, 200);
            private final Color textUnselectedColor = new Color(120, 120, 120);

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();
                int tabWidth = width / 3;
                int tabHeight = height - 6;
                int tabY = 3;
                String[] labels = { "年", "月", "日" };

                // 绘制灰色背景
                g2d.setColor(unselectedColor);
                for (int i = 0; i < 3; i++) {
                    int x = i * tabWidth;
                    g2d.fillRoundRect(x + 2, tabY, tabWidth - 4, tabHeight, 8, 8);
                }

                // 绘制选中背景滑块
                g2d.setColor(selectedColor);
                g2d.fillRoundRect((int) billTabCurrentX[0] + 2, tabY, tabWidth - 4, tabHeight, 8, 8);

                // 绘制文字
                for (int i = 0; i < 3; i++) {
                    int x = i * tabWidth;
                    g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));
                    String text = labels[i];
                    int textWidth = g2d.getFontMetrics().stringWidth(text);
                    int textX = x + (tabWidth - textWidth) / 2;
                    int textY = height / 2 + 5;

                    boolean isSelected = Math.abs(x - billTabCurrentX[0]) < tabWidth / 2;
                    g2d.setColor(isSelected ? Color.WHITE : textUnselectedColor);
                    g2d.drawString(text, textX, textY);
                }
            }
        };

        billTabBar.setPreferredSize(new Dimension(210, 36));
        billTabBar.setOpaque(false);

        billTabBar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int clickX = e.getX();
                int newIndex = clickX / billTabWidth;
                if (newIndex < 0)
                    newIndex = 0;
                if (newIndex > 2)
                    newIndex = 2;

                if (newIndex != billSelectedTab[0]) {
                    billSelectedTab[0] = newIndex;
                    billTabTargetX[0] = newIndex * billTabWidth;
                    if (billTabAnimator[0] != null && billTabAnimator[0].isRunning()) {
                        billTabAnimator[0].stop();
                    }
                    billTabAnimator[0] = new Timer(16, ev -> {
                        billTabCurrentX[0] += (billTabTargetX[0] - billTabCurrentX[0]) * 0.2;
                        if (Math.abs(billTabTargetX[0] - billTabCurrentX[0]) < 1) {
                            billTabCurrentX[0] = billTabTargetX[0];
                            ((Timer) ev.getSource()).stop();
                        }
                        billTabBar.repaint();
                    });
                    billTabAnimator[0].start();
                    billTabBar.repaint();

                    String type;
                    switch (newIndex) {
                        case 0:
                            type = "year";
                            break;
                        case 1:
                            type = "month";
                            break;
                        default:
                            type = "day";
                    }
                    billChartPanelRef[0].updateChart(type);
                }
            }
        });

        // 顶部面板：标签选择栏
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBackground(CARD_BG);
        topPanel.add(typeLabel);
        topPanel.add(billTabBar);

        // 图表面板包装
        JPanel chartWrapper = new JPanel(new BorderLayout());
        chartWrapper.setBackground(Color.WHITE);

        // 账单滚动面板
        JScrollPane billChartScrollPane = new JScrollPane(billChartPanelRef[0]);
        billChartScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        billChartScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        billChartScrollPane.getHorizontalScrollBar().setUnitIncrement(30);
        billChartScrollPane.setPreferredSize(new Dimension(0, 400));

        chartWrapper.add(billChartScrollPane, BorderLayout.CENTER);

        // 添加组件到面板
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(chartWrapper, BorderLayout.CENTER);

        return panel;
    }
}