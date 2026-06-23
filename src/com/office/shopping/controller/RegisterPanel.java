package com.office.shopping.controller; // 声明包名

import com.office.shopping.model.User; // 导入用户模型类
import com.office.shopping.service.UserService; // 导入用户服务类
import com.office.shopping.service.MessageService; // 导入消息服务类
import com.office.shopping.service.FriendService; // 导入好友服务类
import com.office.shopping.util.ActionLogger; // 导入操作日志工具类

import javax.swing.*; // 导入Swing组件包
import java.awt.*; // 导入AWT组件包
import java.awt.event.ActionEvent; // 导入动作事件类
import java.awt.event.ActionListener; // 导入动作事件监听器接口

/**
 * 注册面板类
 * <p>
 * 负责用户注册界面的展示和注册逻辑处理
 * 支持用户名、密码、姓名和角色的输入验证
 * </p>
 *
 * @author 系统开发团队
 * @version 1.0
 */
public class RegisterPanel extends JPanel { // 定义注册面板类
    private JTextField usernameField; // 用户名输入框
    private JPasswordField passwordField; // 密码输入框
    private JPasswordField confirmPasswordField; // 确认密码输入框
    private JTextField nameField; // 姓名输入框
    private JComboBox<String> roleComboBox; // 角色下拉框
    private JButton registerButton; // 注册按钮
    private JButton backButton; // 返回按钮
    private JLabel messageLabel; // 消息提示标签
    private MainController mainController; // 主控制器
    private UserService userService = new UserService(); // 用户服务对象
    private MessageService messageService = new MessageService(); // 消息服务对象
    private FriendService friendService = new FriendService(); // 好友服务对象

    /**
     * 构造方法
     * 
     * @param mainController 主控制器
     */
    public RegisterPanel(MainController mainController) { // 带参数构造方法
        this.mainController = mainController; // 设置主控制器
        setLayout(new BorderLayout()); // 设置边框布局
        setBackground(new Color(245, 245, 250)); // 设置浅灰背景

        // 创建背景渐变面板
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                int width = getWidth();
                int height = getHeight();
                GradientPaint gradient = new GradientPaint(0, 0, new Color(66, 153, 225), width, height,
                        new Color(156, 39, 176));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, width, height);
            }
        };
        backgroundPanel.setLayout(new BorderLayout());
        add(backgroundPanel, BorderLayout.CENTER);

        // 创建卡片面板
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new GridBagLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        cardPanel.setPreferredSize(new Dimension(360, 460));
        cardPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));
        backgroundPanel.add(cardPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints(); // 创建网格约束对象
        gbc.insets = new Insets(12, 15, 12, 15); // 设置组件间距
        gbc.fill = GridBagConstraints.HORIZONTAL; // 设置水平填充
        gbc.weightx = 1.0; // 设置水平权重

        // 标题标签
        JLabel titleLabel = new JLabel("用户注册"); // 创建标题标签
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 28)); // 设置字体
        titleLabel.setHorizontalAlignment(JLabel.CENTER); // 设置居中对齐
        titleLabel.setForeground(new Color(50, 50, 50));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 0; // 设置行位置
        gbc.gridwidth = 2; // 设置跨列数
        gbc.insets = new Insets(0, 15, 25, 15);
        cardPanel.add(titleLabel, gbc); // 添加标题标签

        // 用户名标签和输入框
        JLabel usernameLabel = new JLabel("用户名"); // 创建用户名标签
        usernameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        usernameLabel.setForeground(new Color(80, 80, 80));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 1; // 设置行位置
        gbc.gridwidth = 1; // 设置跨列数
        gbc.insets = new Insets(10, 15, 0, 15);
        cardPanel.add(usernameLabel, gbc); // 添加用户名标签

        // 用户名提示标签
        JLabel usernameHintLabel = new JLabel("（用户名长度需大于等于2个字符）"); // 创建用户名提示标签
        usernameHintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        usernameHintLabel.setForeground(new Color(149, 165, 166)); // 灰色
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 2; // 设置行位置
        gbc.gridwidth = 2; // 设置跨列数
        gbc.insets = new Insets(0, 15, 5, 15);
        cardPanel.add(usernameHintLabel, gbc); // 添加用户名提示标签

        usernameField = new JTextField(20); // 创建用户名输入框
        usernameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        usernameField.setBackground(Color.WHITE);
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 3; // 设置行位置
        gbc.gridwidth = 2; // 设置跨列数
        gbc.insets = new Insets(0, 15, 12, 15);
        cardPanel.add(usernameField, gbc); // 添加用户名输入框

        // 密码标签和输入框
        JLabel passwordLabel = new JLabel("密码"); // 创建密码标签
        passwordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        passwordLabel.setForeground(new Color(80, 80, 80));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 4; // 设置行位置
        gbc.gridwidth = 1; // 设置跨列数
        gbc.insets = new Insets(10, 15, 5, 15);
        cardPanel.add(passwordLabel, gbc); // 添加密码标签

        passwordField = new JPasswordField(20); // 创建密码输入框
        passwordField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 5; // 设置行位置
        gbc.gridwidth = 2; // 设置跨列数
        gbc.insets = new Insets(0, 15, 12, 15);
        cardPanel.add(passwordField, gbc); // 添加密码输入框

        // 确认密码标签和输入框
        JLabel confirmPasswordLabel = new JLabel("确认密码"); // 创建确认密码标签
        confirmPasswordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        confirmPasswordLabel.setForeground(new Color(80, 80, 80));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 6; // 设置行位置
        gbc.gridwidth = 1; // 设置跨列数
        gbc.insets = new Insets(10, 15, 5, 15);
        cardPanel.add(confirmPasswordLabel, gbc); // 添加确认密码标签

        confirmPasswordField = new JPasswordField(20); // 创建确认密码输入框
        confirmPasswordField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        confirmPasswordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 7; // 设置行位置
        gbc.gridwidth = 2; // 设置跨列数
        gbc.insets = new Insets(0, 15, 12, 15);
        cardPanel.add(confirmPasswordField, gbc); // 添加确认密码输入框

        // 姓名标签和输入框
        JLabel nameLabel = new JLabel("姓名"); // 创建姓名标签
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        nameLabel.setForeground(new Color(80, 80, 80));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 8; // 设置行位置
        gbc.gridwidth = 1; // 设置跨列数
        gbc.insets = new Insets(10, 15, 5, 15);
        cardPanel.add(nameLabel, gbc); // 添加姓名标签

        nameField = new JTextField(20); // 创建姓名输入框
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 9; // 设置行位置
        gbc.gridwidth = 2; // 设置跨列数
        gbc.insets = new Insets(0, 15, 12, 15);
        cardPanel.add(nameField, gbc); // 添加姓名输入框

        // 角色标签和下拉框
        JLabel roleLabel = new JLabel("身份"); // 创建角色标签
        roleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        roleLabel.setForeground(new Color(80, 80, 80));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 10; // 设置行位置
        gbc.gridwidth = 1; // 设置跨列数
        gbc.insets = new Insets(10, 15, 5, 15);
        cardPanel.add(roleLabel, gbc); // 添加角色标签

        // 只显示买家和商家两种身份，用中文显示
        String[] roles = { "买家", "商家" }; // 角色选项数组（中文）
        roleComboBox = new JComboBox<>(roles); // 创建角色下拉框
        roleComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        roleComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        roleComboBox.setBackground(Color.WHITE);
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 11; // 设置行位置
        gbc.gridwidth = 2; // 设置跨列数
        gbc.insets = new Insets(0, 15, 15, 15);
        cardPanel.add(roleComboBox, gbc); // 添加角色下拉框

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 12;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 15, 10, 15);
        cardPanel.add(buttonPanel, gbc);

        // 返回按钮
        backButton = new JButton("返回"); // 创建返回按钮
        backButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        backButton.setPreferredSize(new Dimension(150, 42));
        backButton.setBackground(new Color(240, 240, 240));
        backButton.setForeground(new Color(80, 80, 80));
        backButton.setBorder(null);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // 鼠标悬停效果
        backButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                backButton.setBackground(new Color(220, 220, 220));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                backButton.setBackground(new Color(240, 240, 240));
            }
        });
        buttonPanel.add(backButton); // 添加返回按钮

        // 注册按钮
        registerButton = new JButton("注册"); // 创建注册按钮
        registerButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        registerButton.setPreferredSize(new Dimension(150, 42));
        registerButton.setBackground(new Color(66, 153, 225));
        registerButton.setForeground(Color.WHITE);
        registerButton.setBorder(null);
        registerButton.setFocusPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // 鼠标悬停效果
        registerButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                registerButton.setBackground(new Color(52, 131, 235));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                registerButton.setBackground(new Color(66, 153, 225));
            }
        });
        buttonPanel.add(registerButton); // 添加注册按钮

        // 消息提示标签
        messageLabel = new JLabel(""); // 创建消息提示标签
        messageLabel.setHorizontalAlignment(JLabel.CENTER); // 设置居中对齐
        messageLabel.setForeground(Color.RED); // 设置红色字体
        messageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        gbc.gridx = 0; // 设置列位置
        gbc.gridy = 13; // 设置行位置
        gbc.gridwidth = 2; // 设置跨列数
        gbc.insets = new Insets(10, 15, 0, 15);
        cardPanel.add(messageLabel, gbc); // 添加消息提示标签

        // 返回按钮事件监听器
        backButton.addActionListener(new ActionListener() { // 添加点击事件
            @Override
            public void actionPerformed(ActionEvent e) { // 点击事件处理
                mainController.showLoginPanel(); // 显示登录面板
            }
        });

        // 注册按钮事件监听器
        registerButton.addActionListener(new ActionListener() { // 添加点击事件
            @Override
            public void actionPerformed(ActionEvent e) { // 点击事件处理
                registerUser(); // 调用注册用户方法
            }
        });
    }

    /**
     * 注册用户
     */
    private void registerUser() { // 注册用户方法
        String username = usernameField.getText().trim(); // 获取用户名
        String password = new String(passwordField.getPassword()); // 获取密码
        String confirmPassword = new String(confirmPasswordField.getPassword()); // 获取确认密码
        String name = nameField.getText().trim(); // 获取姓名
        String role = (String) roleComboBox.getSelectedItem(); // 获取角色（中文）

        // 验证输入
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || name.isEmpty()) { // 判断必填字段为空
            messageLabel.setText("请填写所有必填字段"); // 显示错误信息
            return; // 返回
        }

        // 验证用户名长度
        if (username.length() < 2) { // 判断用户名长度小于2
            messageLabel.setText("用户名长度需大于等于2个字符"); // 显示错误信息
            return; // 返回
        }

        if (!password.equals(confirmPassword)) { // 判断密码不一致
            messageLabel.setText("两次输入的密码不一致"); // 显示错误信息
            return; // 返回
        }

        // 检查用户名是否已存在
        if (userService.login(username, password) != null) { // 判断用户名已存在
            messageLabel.setText("用户名已存在"); // 显示错误信息
            return; // 返回
        }

        // 将中文角色转换为英文
        String roleEn = "buyer";
        if ("商家".equals(role)) {
            roleEn = "seller";
        }

        // 创建用户对象
        User user = new User(0, username, password, roleEn, name, "", ""); // 创建用户对象

        // 注册用户并获取新用户ID
        int userId = userService.register(user); // 调用注册方法并获取用户ID

        // 设置用户ID到用户对象
        user.setId(userId);

        // 记录注册日志（创建数据，修改前为"无"）
        String afterData = String.format("用户名:%s,角色:%s,姓名:%s", username, role, name);
        ActionLogger.logButtonAction(user, "注册", true, "无", afterData);

        // 记录注册时间
        long registerTime = System.currentTimeMillis();

        // 发送欢迎消息给新用户（管理员ID为1）
        if (userId > 0) {
            // 与管理员建立好友关系
            addFriendWithAdmin(userId);
            sendWelcomeMessage(userId, role, registerTime);
        }

        messageLabel.setForeground(new Color(46, 204, 113));
        messageLabel.setText("注册成功，请登录"); // 显示成功信息

        // 清空表单
        reset(); // 重置表单
    }

    /**
     * 发送欢迎消息给新注册用户
     */
    private void sendWelcomeMessage(int userId, String role, long sendTime) {
        int adminId = 1; // 管理员用户ID
        String welcomeMessage;

        if ("商家".equals(role)) {
            // 商家用户欢迎消息
            welcomeMessage = "欢迎您加入易办购商家平台！\n\n" +
                    "作为商家，您可以：\n" +
                    "1. 发布和管理商品\n" +
                    "2. 处理订单和发货\n" +
                    "3. 查看销售报表\n" +
                    "4. 与买家沟通交流\n\n" +
                    "如有任何问题，请随时联系管理员。";
        } else {
            // 买家用户欢迎消息
            welcomeMessage = "欢迎您注册易办购！\n\n" +
                    "作为买家，您可以：\n" +
                    "1. 浏览和搜索商品\n" +
                    "2. 添加商品到购物车\n" +
                    "3. 下单购买商品\n" +
                    "4. 评价已购买商品\n" +
                    "5. 与商家沟通交流\n\n" +
                    "如有任何问题，请随时联系管理员。";
        }

        try {
            messageService.sendMessage(adminId, userId, welcomeMessage, sendTime);
        } catch (Exception e) {
            // 消息发送失败不影响注册流程
            System.err.println("发送欢迎消息失败: " + e.getMessage());
        }
    }

    /**
     * 新用户注册时与管理员建立好友关系
     */
    private void addFriendWithAdmin(int userId) {
        int adminId = 1; // 管理员用户ID
        try {
            // 双向建立好友关系（用户添加管理员为好友，管理员添加用户为好友）
            friendService.addFriend(userId, adminId);
            friendService.addFriend(adminId, userId);
            // 设置双方关系为已接受
            friendService.acceptFriend(userId, adminId);
            friendService.acceptFriend(adminId, userId);
        } catch (Exception e) {
            // 好友关系建立失败不影响注册流程
            System.err.println("建立好友关系失败: " + e.getMessage());
        }
    }

    /**
     * 重置注册表单
     */
    public void reset() { // 重置注册表单方法
        usernameField.setText(""); // 清空用户名输入框
        passwordField.setText(""); // 清空密码输入框
        confirmPasswordField.setText(""); // 清空确认密码输入框
        nameField.setText(""); // 清空姓名输入框
        roleComboBox.setSelectedIndex(0); // 重置角色选择
        messageLabel.setText(""); // 清空消息提示
        messageLabel.setForeground(Color.RED); // 重置颜色
    }
}