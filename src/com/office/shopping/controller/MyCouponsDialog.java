package com.office.shopping.controller;

import com.office.shopping.model.Coupon;
import com.office.shopping.model.User;
import com.office.shopping.model.UserCoupon;
import com.office.shopping.service.CouponService;
import com.office.shopping.service.UserCouponService;
import com.office.shopping.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.util.Date;
import java.util.List;

/**
 * 我的优惠券对话框
 * <p>
 * 显示用户已领取的优惠券列表，使用卡片形式展示
 * </p>
 *
 * @author 系统开发团队
 * @version 1.0
 */
public class MyCouponsDialog extends JDialog {

    private User currentUser;
    private UserCouponService userCouponService = new UserCouponService();
    private CouponService couponService = new CouponService();
    private UserService userService = new UserService();

    public MyCouponsDialog(JFrame parent, User user) {
        super(parent, "我的优惠券", true);
        this.currentUser = user;
        initUI();
    }

    private void initUI() {
        // 加大窗口尺寸
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        // 顶部标题
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titleLabel = new JLabel("我的优惠券");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        topPanel.add(titleLabel, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);

        // 中间卡片区域
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(245, 245, 245));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        // 加载用户优惠券数据
        loadUserCoupons(centerPanel);

        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadUserCoupons(JPanel centerPanel) {
        // 获取用户的优惠券列表
        List<UserCoupon> userCoupons = userCouponService.getUserCoupons(currentUser.getId());

        if (userCoupons.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无优惠券");
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
            centerPanel.add(emptyLabel);
            return;
        }

        for (UserCoupon userCoupon : userCoupons) {
            Coupon coupon = couponService.getCouponById(userCoupon.getCouponId());
            if (coupon != null) {
                centerPanel.add(createCouponCard(userCoupon, coupon));
                centerPanel.add(Box.createVerticalStrut(15));
            }
        }
    }

    /**
     * 创建优惠券卡片
     */
    private JPanel createCouponCard(UserCoupon userCoupon, Coupon coupon) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        card.setPreferredSize(new Dimension(850, 120));

        // 左侧优惠信息区域
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BorderLayout());
        leftPanel.setBackground(new Color(240, 150, 50)); // 橙色背景
        leftPanel.setPreferredSize(new Dimension(180, 120));

        // 优惠券类型标签
        JLabel typeLabel = new JLabel(getCouponTypeText(coupon.getType()));
        typeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        typeLabel.setForeground(Color.WHITE);
        typeLabel.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 0));
        leftPanel.add(typeLabel, BorderLayout.NORTH);

        // 优惠金额/折扣
        JLabel discountLabel = new JLabel();
        discountLabel.setFont(new Font("微软雅黑", Font.BOLD, 32));
        discountLabel.setForeground(Color.WHITE);
        
        if ("cash".equals(coupon.getType())) {
            discountLabel.setText("¥" + coupon.getCashAmount());
        } else {
            discountLabel.setText(coupon.getDiscount() * 10 + "折");
        }
        discountLabel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        leftPanel.add(discountLabel, BorderLayout.CENTER);

        // 最低消费
        JLabel minAmountLabel = new JLabel("满" + coupon.getMinAmount() + "可用");
        minAmountLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        minAmountLabel.setForeground(new Color(255, 230, 200));
        minAmountLabel.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 0));
        leftPanel.add(minAmountLabel, BorderLayout.SOUTH);

        card.add(leftPanel, BorderLayout.WEST);

        // 右侧详情区域
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);

        // 顶部：优惠券名称和状态
        JPanel topInfoPanel = new JPanel(new BorderLayout());
        topInfoPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(coupon.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 15));
        nameLabel.setForeground(Color.BLACK);
        topInfoPanel.add(nameLabel, BorderLayout.WEST);

        JLabel statusLabel = new JLabel();
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        if ("used".equals(userCoupon.getStatus())) {
            statusLabel.setText("已使用");
            statusLabel.setForeground(Color.GRAY);
        } else if (isExpired(coupon)) {
            statusLabel.setText("已过期");
            statusLabel.setForeground(Color.RED);
        } else {
            statusLabel.setText("未使用");
            statusLabel.setForeground(new Color(0, 150, 0));
        }
        topInfoPanel.add(statusLabel, BorderLayout.EAST);

        rightPanel.add(topInfoPanel, BorderLayout.NORTH);

        // 中间：适用范围
        JPanel middlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        middlePanel.setBackground(Color.WHITE);

        JLabel scopeLabel = new JLabel("适用：");
        scopeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        scopeLabel.setForeground(Color.GRAY);
        middlePanel.add(scopeLabel);

        // 获取卖家信息（店铺名称）
        User seller = userService.getUserById(coupon.getSellerId());
        String shopName = seller != null ? seller.getName() : "未知店铺";
        
        JLabel shopLabel = new JLabel("店铺全场");
        shopLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        shopLabel.setForeground(new Color(52, 152, 219));
        middlePanel.add(shopLabel);

        JLabel shopNameLabel = new JLabel("(" + shopName + ")");
        shopNameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        shopNameLabel.setForeground(Color.BLACK);
        middlePanel.add(shopNameLabel);

        rightPanel.add(middlePanel, BorderLayout.CENTER);

        // 底部：有效期和操作按钮
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);

        // 有效期
        JLabel validityLabel = new JLabel("有效期：" + formatDate(coupon.getStartTime()) + " 至 " + formatDate(coupon.getEndTime()));
        validityLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        validityLabel.setForeground(Color.GRAY);
        bottomPanel.add(validityLabel, BorderLayout.WEST);

        // 跳转按钮
        JButton actionBtn = new JButton("去使用");
        actionBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        actionBtn.setBackground(new Color(52, 152, 219));
        actionBtn.setForeground(Color.WHITE);
        actionBtn.setBorder(null);
        actionBtn.setPreferredSize(new Dimension(70, 28));
        
        if (!"used".equals(userCoupon.getStatus()) && !isExpired(coupon)) {
            actionBtn.addActionListener(e -> handleCouponAction(coupon));
        } else {
            actionBtn.setEnabled(false);
            actionBtn.setBackground(Color.GRAY);
        }
        
        bottomPanel.add(actionBtn, BorderLayout.EAST);

        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        card.add(rightPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * 获取优惠券类型文本
     */
    private String getCouponTypeText(String type) {
        if ("cash".equals(type)) {
            return "代金券";
        } else if ("discount".equals(type)) {
            return "折扣券";
        }
        return "优惠券";
    }

    /**
     * 判断优惠券是否过期
     */
    private boolean isExpired(Coupon coupon) {
        if (coupon.getEndTime() == null) {
            return false;
        }
        return coupon.getEndTime().before(new Date());
    }

    /**
     * 处理优惠券操作
     */
    private void handleCouponAction(Coupon coupon) {
        JOptionPane.showMessageDialog(this, "正在跳转到店铺页面...\n店铺：" + userService.getUserById(coupon.getSellerId()).getName(), 
                "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 格式化日期
     */
    private String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(date);
    }
}