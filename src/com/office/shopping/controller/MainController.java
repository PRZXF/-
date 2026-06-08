package com.office.shopping.controller; // 声明包名

import com.office.shopping.model.User; // 导入用户模型类
import com.office.shopping.service.UserService; // 导入用户服务类
import com.office.shopping.util.ButtonStyle; // 导入按钮样式工具类
import com.office.shopping.util.LocalStorage; // 导入本地存储工具类

import javax.swing.*; // 导入Swing组件包
import java.awt.*; // 导入AWT组件包
import java.awt.event.ActionEvent; // 导入动作事件类
import java.awt.event.ActionListener; // 导入动作事件监听器接口
import java.util.Stack; // 导入栈数据结构

/**
 * 主控制器类
 * <p>
 * 负责管理整个应用的流程，包括登录、注册、页面切换等功能
 * 是应用的核心控制器，协调各个面板之间的交互
 * </p>
 * 
 * @author 系统开发团队
 * @version 1.0
 */
public class MainController { // 定义主控制器类
    /** 主窗口对象 */
    private JFrame frame; // 主窗口

    /**
     * 获取主窗口对象
     * 
     * @return 主窗口JFrame对象
     */
    public JFrame getFrame() {
        return frame;
    }

    /** 登录面板 */
    private LoginPanel loginPanel; // 登录面板

    /** 注册面板 */
    private RegisterPanel registerPanel; // 注册面板

    /** 内容面板，用于显示当前活动面板 */
    private JPanel contentPanel; // 内容面板

    /** 导航面板，包含功能导航按钮 */
    private JPanel navigationPanel; // 导航面板

    /** 主面板，显示商品列表 */
    private MainPanel mainPanel; // 主面板

    /** 购物车面板，显示购物车商品 */
    private CartPanel cartPanel; // 购物车面板

    /** 订单面板，显示用户订单 */
    private OrdersPanel ordersPanel; // 订单面板

    /** 消息面板，显示系统消息 */
    private JPanel messagePanel; // 消息面板

    /** 个人中心面板，显示用户信息 */
    private JPanel profilePanel; // 个人中心面板

    /** 当前登录用户对象 */
    private User currentUser; // 当前用户

    /** 导航按钮 */
    private JButton homeButton; // 主页按钮
    private JButton messageButton; // 消息按钮
    private JButton profileButton; // 个人中心按钮
    private JButton cartButton; // 购物车按钮
    private JButton orderButton; // 订单管理按钮

    /** 管理员面板按钮 */
    private JButton preprocessButton; // 预处理按钮
    private JButton reportButton; // 报表按钮
    private JButton userManageButton; // 用户管理按钮
    private JButton sellerManageButton; // 商家管理按钮
    private JButton productManageButton; // 商品管理按钮

    /** 管理员面板 */
    private JPanel preprocessPanel; // 预处理面板
    private JPanel reportPanel; // 报表面板
    private JScrollPane chartScrollPane; // 用户图表滚动面板
    private JScrollPane billChartScrollPane; // 账单图表滚动面板
    private JPanel userManagePanel; // 用户管理面板
    private JPanel sellerManagePanel; // 商家管理面板
    private JPanel productManagePanel; // 商品管理面板

    /** 当前活动页面 */
    private String currentPage = "home"; // 当前页面标识

    /** 主容器面板引用 */
    private JPanel mainContainer; // 主容器面板

    /** 窗口历史栈 - 用于实现页面回退功能 */
    private Stack<String> windowStack = new Stack<>(); // 窗口历史栈

    /** 用户服务 */
    private UserService userService = new UserService(); // 用户服务

    /**
     * 构造方法
     * <p>
     * 初始化主控制器，创建主窗口和登录、注册面板
     * 启动时检查上次登录记录，若有则自动登录显示商品界面
     * </p>
     */
    public MainController() { // 构造方法
        // 创建主窗口
        frame = new JFrame("易办购"); // 创建主窗口，设置标题
        frame.setSize(1280, 900); // 设置窗口大小，确保能显示15个商品（5行3列）
        frame.setResizable(false); // 设置窗口不可调整大小
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // 设置关闭操作
        frame.setLocationRelativeTo(null); // 设置窗口居中

        // 添加窗口关闭监听器，关闭时保存用户记录
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                // 关闭界面时保存当前用户到上次登录记录
                if (currentUser != null) {
                    LocalStorage.saveUserLogin(currentUser);
                }
                System.exit(0);
            }
        });

        // 初始化登录和注册面板
        loginPanel = new LoginPanel(this); // 创建登录面板
        registerPanel = new RegisterPanel(this); // 创建注册面板

        // 检查是否有上次登录记录
        User lastUser = LocalStorage.loadUserLogin();
        if (lastUser != null) {
            // 使用上次登录的账户自动登录，直接显示商品界面
            loginSuccess(lastUser);
        } else {
            // 创建访客用户，直接进入商品界面浏览
            User guestUser = new User();
            guestUser.setId(0);
            guestUser.setUsername("guest");
            guestUser.setName("访客");
            guestUser.setRole("buyer");
            loginSuccess(guestUser);
        }
        frame.setSize(1280, 900); // 设置窗口大小，确保能显示15个商品（5行3列）
        frame.setVisible(true); // 设置窗口可见
    }

    /**
     * 登录成功处理
     * <p>
     * 处理用户登录成功后的逻辑，包括创建主界面和切换到主面板
     * </p>
     * 
     * @param user 登录成功的用户对象
     */
    public void loginSuccess(User user) { // 登录成功处理方法
        currentUser = user; // 设置当前用户
        frame.remove(loginPanel); // 移除登录面板

        // 创建主布局
        JPanel mainContainer = new JPanel(); // 创建主容器面板
        mainContainer.setLayout(new BorderLayout()); // 设置边框布局
        this.mainContainer = mainContainer; // 保存主容器引用

        // 创建顶部用户信息面板
        JPanel topPanel = new JPanel(); // 创建顶部面板
        topPanel.setLayout(new BorderLayout()); // 设置边框布局
        topPanel.setBackground(Color.WHITE); // 设置白色背景
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220))); // 设置底部边框

        // 左侧易办购图标
        JPanel logoPanel = new JPanel(); // 创建Logo面板
        logoPanel.setLayout(new FlowLayout(FlowLayout.LEFT)); // 设置流式布局，左对齐
        logoPanel.setBackground(Color.WHITE); // 设置白色背景
        logoPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 0)); // 设置边距

        ImageIcon logoIcon = new ImageIcon("img/sysimg/易办购字体图标.png"); // 创建Logo图标
        Image scaledLogo = logoIcon.getImage().getScaledInstance(120, 40, Image.SCALE_SMOOTH); // 缩放Logo
        JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo)); // 创建Logo标签
        logoPanel.add(logoLabel); // 添加Logo到面板
        topPanel.add(logoPanel, BorderLayout.WEST); // 添加Logo面板到顶部面板西部

        // 右侧用户信息
        JPanel userPanel = new JPanel(); // 创建用户信息面板
        userPanel.setLayout(new FlowLayout(FlowLayout.RIGHT)); // 设置流式布局，右对齐
        userPanel.setBackground(Color.WHITE); // 设置白色背景
        userPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 20)); // 设置边距

        // 判断是否为访客模式
        boolean isGuest = currentUser.getId() == 0 || "guest".equals(currentUser.getUsername());

        JLabel welcomeLabel;
        JButton actionButton;

        if (isGuest) {
            welcomeLabel = new JLabel("欢迎来到易办购"); // 创建欢迎标签
            actionButton = new JButton("登录"); // 创建登录按钮
            actionButton.setBackground(new Color(66, 153, 225));
            actionButton.setForeground(Color.WHITE);
            actionButton.setBorder(null);
            actionButton.setFocusPainted(false);
        } else {
            welcomeLabel = new JLabel("欢迎，" + currentUser.getName() + "（" + currentUser.getRole() + "）"); // 创建欢迎标签
            actionButton = new JButton("退出登录"); // 创建退出登录按钮
            actionButton.setBackground(new Color(220, 53, 69));
            actionButton.setForeground(Color.WHITE);
            actionButton.setBorder(null);
            actionButton.setFocusPainted(false);
        }
        actionButton.setPreferredSize(new Dimension(80, 30));
        actionButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        userPanel.add(welcomeLabel); // 添加欢迎标签
        userPanel.add(Box.createHorizontalStrut(15)); // 添加水平间距
        userPanel.add(actionButton); // 添加操作按钮
        topPanel.add(userPanel, BorderLayout.EAST); // 添加用户面板到顶部面板东部

        // 设置按钮事件
        actionButton.addActionListener(e -> {
            if (currentUser.getId() == 0 || "guest".equals(currentUser.getUsername())) {
                // 访客点击登录，显示登录面板
                showLoginPanel();
            } else {
                // 用户点击退出登录，清除登录记录并显示登录面板
                LocalStorage.clearUserLogin();
                showLoginPanel();
            }
        });

        mainContainer.add(topPanel, BorderLayout.NORTH); // 添加顶部面板到主容器北部

        // 创建内容面板
        contentPanel = new JPanel(); // 创建内容面板
        contentPanel.setLayout(new CardLayout()); // 设置卡片布局
        mainContainer.add(contentPanel, BorderLayout.CENTER); // 添加内容面板到主容器中央

        // 创建底部导航面板
        navigationPanel = new JPanel(); // 创建导航面板
        navigationPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10)); // 设置流式布局，居中对齐
        navigationPanel.setBackground(Color.WHITE); // 设置白色背景
        navigationPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235))); // 设置顶部边框

        homeButton = new JButton("主页"); // 创建主页按钮
        messageButton = new JButton("消息"); // 创建消息按钮
        profileButton = new JButton("个人中心"); // 创建个人中心按钮

        // 初始化所有导航按钮为非激活状态
        ButtonStyle.setNavInactive(homeButton); // 设置主页按钮为非激活状态
        ButtonStyle.setNavInactive(messageButton); // 设置消息按钮为非激活状态
        ButtonStyle.setNavInactive(profileButton); // 设置个人中心按钮为非激活状态

        // 默认主页高亮
        ButtonStyle.setNavActive(homeButton); // 设置主页按钮为激活状态

        // 根据用户角色添加不同的按钮
        if ("seller".equals(currentUser.getRole())) { // 判断用户角色为卖家
            // 卖家显示订单管理
            orderButton = new JButton("订单管理"); // 创建订单管理按钮
            profileButton.setText("店铺中心"); // 卖家显示店铺中心
            ButtonStyle.setNavInactive(orderButton); // 设置非激活状态
            navigationPanel.add(homeButton); // 添加主页按钮
            navigationPanel.add(messageButton); // 添加消息按钮
            navigationPanel.add(orderButton); // 添加订单管理按钮
            navigationPanel.add(profileButton); // 添加店铺中心按钮

            // 订单管理按钮事件
            orderButton.addActionListener(new ActionListener() { // 添加点击事件
                @Override
                public void actionPerformed(ActionEvent e) { // 点击事件处理
                    setActiveNav("order"); // 设置活动导航
                    // 将当前页面压入栈
                    windowStack.push(currentPage);
                    currentPage = "order"; // 更新当前页面
                    showOrdersPanel(); // 显示订单面板
                    System.out.println("=== 窗口打开 ===");
                    printStack(); // 输出栈信息
                }
            });
        } else if ("admin".equals(currentUser.getRole())) { // 用户角色为管理员
            // 管理员显示5个管理页面，不显示主页和个人中心

            preprocessButton = new JButton("预处理");
            reportButton = new JButton("报表");
            userManageButton = new JButton("用户管理");
            sellerManageButton = new JButton("商家管理");
            productManageButton = new JButton("商品管理");

            ButtonStyle.setNavInactive(preprocessButton);
            ButtonStyle.setNavInactive(reportButton);
            ButtonStyle.setNavInactive(userManageButton);
            ButtonStyle.setNavInactive(sellerManageButton);
            ButtonStyle.setNavInactive(productManageButton);

            navigationPanel.add(preprocessButton);
            navigationPanel.add(reportButton);
            navigationPanel.add(userManageButton);
            navigationPanel.add(sellerManageButton);
            navigationPanel.add(productManageButton);

            // 预处理按钮事件
            preprocessButton.addActionListener(e -> {
                setActiveNav("preprocess");
                windowStack.push(currentPage);
                currentPage = "preprocess";
                showPanel("preprocess");
                System.out.println("=== 窗口打开 ===");
                printStack();
            });

            // 报表按钮事件
            reportButton.addActionListener(e -> {
                setActiveNav("report");
                windowStack.push(currentPage);
                currentPage = "report";
                showPanel("report");
                System.out.println("=== 窗口打开 ===");
                printStack();

                // 滚动图表到最右边
                new Timer(100, evt -> {
                    if (chartScrollPane != null) {
                        JScrollBar hsb = chartScrollPane.getHorizontalScrollBar();
                        hsb.setValue(hsb.getMaximum());
                    }
                    if (billChartScrollPane != null) {
                        JScrollBar hsb2 = billChartScrollPane.getHorizontalScrollBar();
                        hsb2.setValue(hsb2.getMaximum());
                    }
                    ((Timer) evt.getSource()).stop();
                }).start();
            });

            // 用户管理按钮事件
            userManageButton.addActionListener(e -> {
                setActiveNav("userManage");
                windowStack.push(currentPage);
                currentPage = "userManage";
                showPanel("userManage");
                System.out.println("=== 窗口打开 ===");
                printStack();
            });

            // 商家管理按钮事件
            sellerManageButton.addActionListener(e -> {
                setActiveNav("sellerManage");
                windowStack.push(currentPage);
                currentPage = "sellerManage";
                showPanel("sellerManage");
                System.out.println("=== 窗口打开 ===");
                printStack();
            });

            // 商品管理按钮事件
            productManageButton.addActionListener(e -> {
                setActiveNav("productManage");
                windowStack.push(currentPage);
                currentPage = "productManage";
                showPanel("productManage");
                System.out.println("=== 窗口打开 ===");
                printStack();
            });
        } else { // 用户角色为买家
            // 买家显示购物车
            cartButton = new JButton("购物车"); // 创建购物车按钮
            ButtonStyle.setNavInactive(cartButton); // 设置非激活状态
            navigationPanel.add(homeButton); // 添加主页按钮
            navigationPanel.add(messageButton); // 添加消息按钮
            navigationPanel.add(cartButton); // 添加购物车按钮
            navigationPanel.add(profileButton); // 添加个人中心按钮

            // 购物车按钮事件
            cartButton.addActionListener(new ActionListener() { // 添加点击事件

                @Override
                public void actionPerformed(ActionEvent e) { // 点击事件处理
                    setActiveNav("cart"); // 设置活动导航
                    // 将当前页面压入栈
                    windowStack.push(currentPage);
                    currentPage = "cart"; // 更新当前页面
                    // 重新初始化购物车面板，确保数据最新
                    contentPanel.remove(cartPanel); // 移除旧购物车面板
                    cartPanel = new CartPanel(MainController.this, currentUser); // 创建新购物车面板
                    contentPanel.add(cartPanel, "cart"); // 添加到内容面板
                    System.out.println("=== 窗口打开 ===");
                    printStack(); // 输出栈信息
                    CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
                    cl.show(contentPanel, "cart"); // 显示购物车面板
                }
            });
        }
        mainContainer.add(navigationPanel, BorderLayout.SOUTH); // 添加导航面板到主容器南部

        // 初始化各个面板
        mainPanel = new MainPanel(this, currentUser); // 创建主面板
        cartPanel = new CartPanel(this, currentUser); // 创建购物车面板
        ordersPanel = new OrdersPanel(this, currentUser); // 创建订单面板

        // 创建消息面板
        messagePanel = new JPanel(); // 创建消息面板
        messagePanel.setLayout(new BorderLayout()); // 设置边框布局

        JLabel messageTitle = new JLabel("消息中心"); // 创建消息标题
        messageTitle.setFont(new Font("宋体", Font.BOLD, 18)); // 设置字体
        messageTitle.setHorizontalAlignment(JLabel.CENTER); // 设置居中
        messagePanel.add(messageTitle, BorderLayout.NORTH); // 添加标题到北部
        JLabel messageContent = new JLabel("暂无消息", JLabel.CENTER); // 创建消息内容
        messagePanel.add(messageContent, BorderLayout.CENTER); // 添加内容到中央

        // 创建个人中心面板
        profilePanel = new ProfilePanel(this, currentUser); // 创建个人中心面板

        // 创建管理员面板
        preprocessPanel =

                createAdminPanel("预处理");
        JPanel reportContentPanel = createReportPanel(); // 报表面板使用自定义面板
        // 将报表面板包装在滚动面板中
        JScrollPane reportScrollPane = new JScrollPane(reportContentPanel);
        reportScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        reportScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        userManagePanel = createAdminPanel("用户管理");
        sellerManagePanel = createAdminPanel("商家管理");
        productManagePanel = createAdminPanel("商品管理");

        // 将面板添加到内容面板
        contentPanel.add(mainPanel, "main"); // 添加主面板
        contentPanel.add(messagePanel, "message"); // 添加消息面板
        contentPanel.add(cartPanel, "cart"); // 添加购物车面板
        contentPanel.add(profilePanel, "profile"); // 添加个人中心面板
        contentPanel.add(preprocessPanel, "preprocess"); // 添加预处理面板
        contentPanel.add(reportScrollPane, "report"); // 添加报表面板
        contentPanel.add(userManagePanel, "userManage"); // 添加用户管理面板
        contentPanel.add(sellerManagePanel, "sellerManage"); // 添加商家管理面板
        contentPanel.add(productManagePanel, "productManage"); // 添加商品管理面板

        // 显示主面板
        CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
        if ("admin".equals(currentUser.getRole())) {
            cl.show(contentPanel, "preprocess"); // 管理员默认显示预处理页面
            setActiveNav("preprocess");
            currentPage = "preprocess";
            windowStack.push("preprocess");
        } else {
            cl.show(contentPanel, "main"); // 其他用户显示主面板
            windowStack.push("home");
        }
        System.out.println("=== 窗口栈初始化 ===");
        printStack();

        // 事件监听器
        homeButton.addActionListener(new ActionListener() { // 添加主页按钮事件
            @Override
            public void actionPerformed(ActionEvent e) { // 点击事件处理
                setActiveNav("home"); // 设置活动导航
                // 将当前页面压入栈（如果不是主页）
                if (!"home".equals(currentPage)) {
                    windowStack.push(currentPage);
                    System.out.println("=== 窗口打开 ===");
                    printStack(); // 输出栈信息
                }
                currentPage = "home"; // 更新当前页面
                // 重新初始化主面板，实现页面刷新
                contentPanel.remove(mainPanel); // 移除旧主面板
                mainPanel = new MainPanel(MainController.this, currentUser); // 创建新主面板
                contentPanel.add(mainPanel, "main"); // 添加到内容面板
                CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
                cl.show(contentPanel, "main"); // 显示主面板
            }
        });

        messageButton.addActionListener(new ActionListener() { // 添加消息按钮事件
            @Override
            public void actionPerformed(ActionEvent e) { // 点击事件处理
                setActiveNav("message"); // 设置活动导航
                // 将当前页面压入栈
                windowStack.push(currentPage);
                currentPage = "message"; // 更新当前页面
                System.out.println("=== 窗口打开 ===");
                printStack(); // 输出栈信息
                // 重新初始化消息面板，实现页面刷新
                contentPanel.remove(messagePanel); // 移除旧消息面板
                messagePanel = new JPanel(); // 创建新消息面板
                messagePanel.setLayout(new BorderLayout()); // 设置边框布局
                JLabel messageTitle1 = new JLabel("消息中心"); // 创建消息标题
                messageTitle1.setFont(new Font("宋体", Font.BOLD, 18)); // 设置字体
                messageTitle1.setHorizontalAlignment(JLabel.CENTER); // 设置居中
                messagePanel.add(messageTitle1, BorderLayout.NORTH); // 添加标题到北部
                JLabel messageContent1 = new JLabel("暂无消息", JLabel.CENTER); // 创建消息内容
                messagePanel.add(messageContent1, BorderLayout.CENTER); // 添加内容到中央
                contentPanel.add(messagePanel, "message"); // 添加到内容面板
                CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
                cl.show(contentPanel, "message"); // 显示消息面板
            }
        });

        profileButton.addActionListener(new ActionListener() { // 添加个人中心按钮事件
            @Override
            public void actionPerformed(ActionEvent e) { // 点击事件处理
                setActiveNav("profile"); // 设置活动导航
                // 将当前页面压入栈
                windowStack.push(currentPage);
                currentPage = "profile"; // 更新当前页面
                System.out.println("=== 窗口打开 ===");
                printStack(); // 输出栈信息
                contentPanel.remove(profilePanel); // 移除旧个人中心面板
                profilePanel = new ProfilePanel(MainController.this, currentUser); // 创建新个人中心面板
                contentPanel.add(profilePanel, "profile"); // 添加到内容面板
                CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
                cl.show(contentPanel, "profile"); // 显示个人中心面板
            }
        });

        frame.add(mainContainer); // 添加主容器到窗口
        frame.revalidate(); // 重新验证布局
        frame.repaint(); // 重新绘制
    }

    /**
     * 退出登录
     */
    public void logout() { // 退出登录方法
        currentUser = null; // 清空当前用户

        // 移除所有面板
        Component[] components = frame.getContentPane().getComponents(); // 获取所有组件
        for (Component component : components) { // 遍历组件
            frame.remove(component); // 移除组件
        }

        loginPanel.reset(); // 重置登录面板
        frame.add(loginPanel); // 添加登录面板
        frame.revalidate(); // 重新验证布局
        frame.repaint(); // 重新绘制
    }

    /**
     * 设置当前活动导航按钮
     */
    private void setActiveNav(String page) { // 设置活动导航方法
        currentPage = page; // 设置当前页面

        // 重置所有导航按钮为非激活状态
        ButtonStyle.setNavInactive(homeButton); // 主页按钮设为非激活
        ButtonStyle.setNavInactive(messageButton); // 消息按钮设为非激活
        ButtonStyle.setNavInactive(profileButton); // 个人中心按钮设为非激活

        if (cartButton != null) { // 判断购物车按钮存在
            ButtonStyle.setNavInactive(cartButton); // 购物车按钮设为非激活
        }
        if (orderButton != null) { // 判断订单按钮存在
            ButtonStyle.setNavInactive(orderButton); // 订单按钮设为非激活
        }
        // 重置管理员面板按钮
        if (preprocessButton != null)
            ButtonStyle.setNavInactive(preprocessButton);
        if (reportButton != null)
            ButtonStyle.setNavInactive(reportButton);
        if (userManageButton != null)
            ButtonStyle.setNavInactive(userManageButton);
        if (sellerManageButton != null)
            ButtonStyle.setNavInactive(sellerManageButton);
        if (productManageButton != null)
            ButtonStyle.setNavInactive(productManageButton);

        // 设置当前页面按钮为激活状态
        switch (page) { // 根据页面标识设置激活状态
            case "home": // 主页
                ButtonStyle.setNavActive(homeButton); // 激活主页按钮
                break;
            case "message": // 消息
                ButtonStyle.setNavActive(messageButton); // 激活消息按钮
                break;
            case "cart": // 购物车
                if (cartButton != null) { // 判断购物车按钮存在
                    ButtonStyle.setNavActive(cartButton); // 激活购物车按钮
                }
                break;
            case "order": // 订单
                if (orderButton != null) { // 判断订单按钮存在
                    ButtonStyle.setNavActive(orderButton); // 激活订单按钮
                }
                break;
            case "profile": // 个人中心
                ButtonStyle.setNavActive(profileButton); // 激活个人中心按钮
                break;
            // 管理员面板导航
            case "preprocess":
                if (preprocessButton != null)
                    ButtonStyle.setNavActive(preprocessButton);
                break;
            case "report":
                if (reportButton != null)
                    ButtonStyle.setNavActive(reportButton);
                break;
            case "userManage":
                if (userManageButton != null)
                    ButtonStyle.setNavActive(userManageButton);
                break;
            case "sellerManage":
                if (sellerManageButton != null)
                    ButtonStyle.setNavActive(sellerManageButton);
                break;
            case "productManage":
                if (productManageButton != null)
                    ButtonStyle.setNavActive(productManageButton);
                break;
        }
    }

    /**
     * 显示购物车面板
     */
    public void showCartPanel() { // 显示购物车面板方法
        CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
        cl.show(contentPanel, "cart"); // 显示购物车面板
    }

    /**
     * 关闭当前窗口并删除栈顶元素
     * 删除栈顶后返回上一个页面
     */
    public void closeWindow() { // 关闭窗口方法
        System.out.println("=== 窗口关闭 ===");
        printStack(); // 输出关闭前的栈信息

        if (!windowStack.isEmpty()) { // 判断栈是否为空
            // 删除栈顶元素（当前页面的上一页记录）
            windowStack.pop();

            // 如果栈中还有页面，导航到新的栈顶页面
            if (!windowStack.isEmpty()) {
                String previousPage = windowStack.pop(); // 弹出新的栈顶页面
                switch (previousPage) {
                    case "home":
                        setActiveNav("home");
                        contentPanel.remove(mainPanel);
                        mainPanel = new MainPanel(MainController.this, currentUser);
                        contentPanel.add(mainPanel, "main");
                        break;
                    case "message":
                        setActiveNav("message");
                        messagePanel = new JPanel();
                        messagePanel.setLayout(new BorderLayout());
                        JLabel messageTitle = new JLabel("消息中心");
                        messageTitle.setFont(new Font("宋体", Font.BOLD, 18));
                        messageTitle.setHorizontalAlignment(JLabel.CENTER);
                        messagePanel.add(messageTitle, BorderLayout.NORTH);
                        JLabel messageContent = new JLabel("暂无消息", JLabel.CENTER);
                        messagePanel.add(messageContent, BorderLayout.CENTER);
                        contentPanel.add(messagePanel, "message");
                        break;
                    case "cart":
                        setActiveNav("cart");
                        contentPanel.remove(cartPanel);
                        cartPanel = new CartPanel(MainController.this, currentUser);
                        contentPanel.add(cartPanel, "cart");
                        break;
                    case "order":
                        setActiveNav("order");
                        ordersPanel = new OrdersPanel(this, currentUser);
                        contentPanel.add(ordersPanel, "orders");
                        break;
                    case "profile":
                        setActiveNav("profile");
                        contentPanel.remove(profilePanel);
                        profilePanel = new ProfilePanel(MainController.this, currentUser);
                        contentPanel.add(profilePanel, "profile");
                        break;
                }
                currentPage = previousPage; // 更新当前页面
                CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
                cl.show(contentPanel, previousPage); // 显示上一个页面

                System.out.println("=== 关闭完成 ===");
                printStack(); // 输出关闭后的栈信息
            }
        } else {
            System.out.println("=== 关闭完成（栈为空）===");
            printStack(); // 输出关闭后的栈信息
        }
    }

    /**
     * 判断是否可以返回
     * 
     * @return true 如果可以返回，false 否则
     */
    public boolean canGoBack() {
        return !windowStack.isEmpty();
    }

    /**
     * 获取窗口栈（用于外部访问）
     * 
     * @return 窗口栈对象
     */
    public Stack<String> getWindowStack() {
        return windowStack;
    }

    /**
     * 获取窗口栈的大小
     * 
     * @return 栈中页面的数量
     */
    public int getStackSize() {
        return windowStack.size();
    }

    /**
     * 获取窗口栈中的所有页面历史
     * 
     * @return 包含所有页面名称的数组
     */
    public String[] getStackHistory() {
        return windowStack.toArray(new String[0]);
    }

    /**
     * 导航到栈中的指定页面
     * 
     * @param index 栈中的索引位置（0为最早的页面）
     * @return true 如果导航成功，false 否则
     */
    public boolean navigateToPage(int index) {
        if (index < 0 || index >= windowStack.size()) {
            return false;
        }

        // 弹出index之后的所有页面
        while (windowStack.size() > index + 1) {
            windowStack.pop();
        }

        // 获取目标页面并显示
        String targetPage = windowStack.pop();
        switch (targetPage) {
            case "home":
                setActiveNav("home");
                contentPanel.remove(mainPanel);
                mainPanel = new MainPanel(MainController.this, currentUser);
                contentPanel.add(mainPanel, "main");
                break;
            case "message":
                setActiveNav("message");
                messagePanel = new JPanel();
                messagePanel.setLayout(new BorderLayout());
                JLabel messageTitle = new JLabel("消息中心");
                messageTitle.setFont(new Font("宋体", Font.BOLD, 18));
                messageTitle.setHorizontalAlignment(JLabel.CENTER);
                messagePanel.add(messageTitle, BorderLayout.NORTH);
                JLabel messageContent = new JLabel("暂无消息", JLabel.CENTER);
                messagePanel.add(messageContent, BorderLayout.CENTER);
                contentPanel.add(messagePanel, "message");
                break;
            case "cart":
                setActiveNav("cart");
                contentPanel.remove(cartPanel);
                cartPanel = new CartPanel(MainController.this, currentUser);
                contentPanel.add(cartPanel, "cart");
                break;
            case "order":
                setActiveNav("order");
                ordersPanel = new OrdersPanel(this, currentUser);
                contentPanel.add(ordersPanel, "orders");
                break;
            case "profile":
                setActiveNav("profile");
                contentPanel.remove(profilePanel);
                profilePanel = new ProfilePanel(MainController.this, currentUser);
                contentPanel.add(profilePanel, "profile");
                break;
            default:
                return false;
        }
        currentPage = targetPage;
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, targetPage);
        return true;
    }

    /**
     * 清空窗口栈
     */
    public void clearStack() {
        windowStack.clear();
    }

    /**
     * 打印窗口栈内容（用于调试）
     */
    public void printStack() {
        System.out.println("窗口栈内容（从底到顶）:");
        for (int i = 0; i < windowStack.size(); i++) {
            System.out.println("  [" + i + "] " + windowStack.get(i));
        }
        System.out.println("  当前页面: " + currentPage);
    }

    /**
     * 显示订单面板
     */
    public void showOrdersPanel() { // 显示订单面板方法
        // 移除旧的订单面板
        if (contentPanel.getComponentCount() > 0) { // 判断内容面板有组件
            Component[] components = contentPanel.getComponents(); // 获取所有组件
            for (Component component : components) { // 遍历组件
                if (component instanceof OrdersPanel) { // 判断是订单面板
                    contentPanel.remove(component); // 移除订单面板
                    break; // 退出循环
                }
            }
        }

        // 创建新的订单面板
        ordersPanel = new OrdersPanel(this, currentUser); // 创建新订单面板
        contentPanel.add(ordersPanel, "orders"); // 添加到内容面板

        // 显示订单面板
        CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
        cl.show(contentPanel, "orders"); // 显示订单面板
    }

    /**
     * 创建管理员面板
     */
    private JPanel createAdminPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 标题栏
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BorderLayout());
        titlePanel.setBackground(new Color(245, 245, 245));
        titlePanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        titlePanel.add(titleLabel, BorderLayout.WEST);

        panel.add(titlePanel, BorderLayout.NORTH);

        // 内容区域
        JPanel contentPanelInner = new JPanel();
        contentPanelInner.setLayout(new BoxLayout(contentPanelInner, BoxLayout.Y_AXIS));
        contentPanelInner.setBackground(Color.WHITE);
        contentPanelInner.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel placeholder = new JLabel("功能开发中...");
        placeholder.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        placeholder.setForeground(new Color(150, 150, 150));
        placeholder.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanelInner.add(Box.createVerticalGlue());
        contentPanelInner.add(placeholder);
        contentPanelInner.add(Box.createVerticalGlue());

        panel.add(contentPanelInner, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建报表面板
     */
    private JPanel createReportPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 标题栏
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BorderLayout());
        titlePanel.setBackground(new Color(245, 245, 245));
        titlePanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        JLabel titleLabel = new JLabel("报表");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        titlePanel.add(titleLabel, BorderLayout.WEST);
        panel.add(titlePanel, BorderLayout.NORTH);

        // 主内容区域（可滚动）
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(Color.WHITE);
        mainContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 用户统计卡片
        JPanel statsCardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsCardsPanel.setBackground(Color.WHITE);
        statsCardsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        int[] userStats = userService.getUserCountStats();

        JPanel totalCard = createStatCard("总用户数", String.valueOf(userStats[0]), new Color(41, 128, 185));
        JPanel sellerCard = createStatCard("商家用户", String.valueOf(userStats[1]), new Color(39, 174, 96));
        JPanel buyerCard = createStatCard("买家用户", String.valueOf(userStats[2]), new Color(155, 89, 182));

        statsCardsPanel.add(totalCard);
        statsCardsPanel.add(sellerCard);
        statsCardsPanel.add(buyerCard);
        mainContent.add(statsCardsPanel);
        mainContent.add(Box.createVerticalStrut(20));

        // ========== 用户增长趋势图表 ==========
        JPanel userChartSection = new JPanel();
        userChartSection.setLayout(new BorderLayout());
        userChartSection.setBackground(Color.WHITE);
        userChartSection.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                "用户增长趋势"));

        // 时间粒度滑动导航栏
        JPanel sliderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sliderPanel.setBackground(Color.WHITE);

        JLabel typeLabel = new JLabel("时间粒度:");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        sliderPanel.add(typeLabel);

        // 滑动导航栏
        String[] labels = { "年", "月", "日" };

        // 用于在事件处理中引用chartPanel
        final UserChartPanel[] chartPanelRef = { null };
        final int selectedIndex = 2; // 默认选中"日"

        // 滑动导航栏动画状态
        final int[] tabCurrentX = { 140 }; // 默认选中"日"位置 (70*2)
        final int[] tabTargetX = { 140 };
        final Timer[] tabAnimator = { null };

        // 创建滑动导航栏面板
        JPanel tabBar = new JPanel() {
            private final Color selectedColor = new Color(41, 128, 185);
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

                // 绘制灰色背景
                g2d.setColor(unselectedColor);
                for (int i = 0; i < 3; i++) {
                    int x = i * tabWidth;
                    g2d.fillRoundRect(x + 2, tabY, tabWidth - 4, tabHeight, 8, 8);
                }

                // 绘制选中背景滑块 - 计算对齐到最近的tab位置
                int alignedX = Math.round(tabCurrentX[0] / (float) tabWidth) * tabWidth;
                g2d.setColor(selectedColor);
                g2d.fillRoundRect(alignedX + 2, tabY, tabWidth - 4, tabHeight, 8, 8);

                // 绘制文字
                for (int i = 0; i < 3; i++) {
                    int x = i * tabWidth;
                    g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));
                    String text = labels[i];
                    int textWidth = g2d.getFontMetrics().stringWidth(text);
                    int textX = x + (tabWidth - textWidth) / 2;
                    int textY = height / 2 + 5;

                    // 判断是否是选中项
                    boolean isSelected = Math.abs(x - tabCurrentX[0]) < tabWidth / 2;
                    g2d.setColor(isSelected ? Color.WHITE : textUnselectedColor);
                    g2d.drawString(text, textX, textY);
                }
            }
        };

        final int[] selectedTab = { 2 }; // 当前选中索引
        final int tabWidth = 70;

        tabBar.setPreferredSize(new Dimension(210, 36));
        tabBar.setOpaque(false);

        // 点击事件
        tabBar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int clickX = e.getX();
                int newIndex = clickX / tabWidth;
                if (newIndex < 0)
                    newIndex = 0;
                if (newIndex > 2)
                    newIndex = 2;

                if (newIndex != selectedTab[0]) {
                    selectedTab[0] = newIndex;
                    // 触发动画
                    tabTargetX[0] = newIndex * tabWidth;
                    if (tabAnimator[0] != null && tabAnimator[0].isRunning()) {
                        tabAnimator[0].stop();
                    }
                    tabAnimator[0] = new Timer(16, ev -> {
                        tabCurrentX[0] += (tabTargetX[0] - tabCurrentX[0]) * 0.2;
                        if (Math.abs(tabTargetX[0] - tabCurrentX[0]) < 1) {
                            tabCurrentX[0] = tabTargetX[0];
                            ((Timer) ev.getSource()).stop();
                        }
                        tabBar.repaint();
                    });
                    tabAnimator[0].start();
                    tabBar.repaint();

                    // 确定类型并更新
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
                    if (chartPanelRef[0] != null) {
                        chartPanelRef[0].updateChart(type);
                    }
                }
            }
        });

        sliderPanel.add(tabBar);

        userChartSection.add(sliderPanel, BorderLayout.NORTH);

        // 图表面板（带横向滚动）
        JPanel chartWrapper = new JPanel(new BorderLayout());
        chartWrapper.setBackground(Color.WHITE);

        chartPanelRef[0] = new UserChartPanel("day");
        final UserChartPanel chartPanel = chartPanelRef[0];
        chartScrollPane = new JScrollPane(chartPanel);
        chartScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        chartScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        chartScrollPane.getHorizontalScrollBar().setUnitIncrement(30);
        chartScrollPane.setPreferredSize(new Dimension(0, 450));

        // 默认滚动到最右边
        new Timer(100, e -> {
            JScrollBar hsb = chartScrollPane.getHorizontalScrollBar();
            hsb.setValue(hsb.getMaximum());
            ((Timer) e.getSource()).stop();
        }).start();

        chartWrapper.add(chartScrollPane, BorderLayout.CENTER);

        // 图例
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        legendPanel.setBackground(Color.WHITE);

        JPanel totalLegend = createLegendItem("总用户数", new Color(41, 128, 185));
        JPanel sellerLegend = createLegendItem("商家数量", new Color(39, 174, 96));
        JPanel buyerLegend = createLegendItem("买家数量", new Color(155, 89, 182));

        legendPanel.add(totalLegend);
        legendPanel.add(sellerLegend);
        legendPanel.add(buyerLegend);
        chartWrapper.add(legendPanel, BorderLayout.SOUTH);

        userChartSection.add(chartWrapper, BorderLayout.CENTER);

        mainContent.add(userChartSection);
        mainContent.add(Box.createVerticalStrut(20));

        // ========== 账单报表 ==========
        JPanel billChartSection = new JPanel();
        billChartSection.setLayout(new BorderLayout());
        billChartSection.setBackground(Color.WHITE);
        billChartSection.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                "账单统计"));

        // 账单时间粒度滑动导航栏
        JPanel billSliderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        billSliderPanel.setBackground(Color.WHITE);

        JLabel billTypeLabel = new JLabel("时间粒度:");
        billTypeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        billSliderPanel.add(billTypeLabel);

        // 用于在事件处理中引用billChartPanel
        final BillChartPanel[] billChartPanelRef = { null };

        // 账单滑动导航栏动画状态
        final int[] billTabCurrentX = { 140 }; // 默认选中"日"位置
        final int[] billTabTargetX = { 140 };
        final Timer[] billTabAnimator = { null };

        // 创建账单滑动导航栏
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

                // 绘制选中背景滑块 - 计算对齐到最近的tab位置
                int alignedX = Math.round(billTabCurrentX[0] / (float) tabWidth) * tabWidth;
                g2d.setColor(selectedColor);
                g2d.fillRoundRect(alignedX + 2, tabY, tabWidth - 4, tabHeight, 8, 8);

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

        final int[] billSelectedTab = { 2 }; // 默认选中"日"
        final int billTabWidth = 70;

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
                    if (billChartPanelRef[0] != null) {
                        billChartPanelRef[0].updateChart(type);
                    }
                }
            }
        });

        billSliderPanel.add(billTabBar);

        billChartSection.add(billSliderPanel, BorderLayout.NORTH);

        // 账单图表
        JPanel billChartWrapper = new JPanel(new BorderLayout());
        billChartWrapper.setBackground(Color.WHITE);

        billChartPanelRef[0] = new BillChartPanel("day");
        final BillChartPanel billChartPanel = billChartPanelRef[0];
        billChartScrollPane = new JScrollPane(billChartPanel);
        billChartScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        billChartScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        billChartScrollPane.getHorizontalScrollBar().setUnitIncrement(30);
        billChartScrollPane.setPreferredSize(new Dimension(0, 450));

        // 默认滚动到最右边
        new Timer(100, e -> {
            JScrollBar hsb = billChartScrollPane.getHorizontalScrollBar();
            hsb.setValue(hsb.getMaximum());
            ((Timer) e.getSource()).stop();
        }).start();

        billChartWrapper.add(billChartScrollPane, BorderLayout.CENTER);

        // 账单图例
        JPanel billLegendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        billLegendPanel.setBackground(Color.WHITE);

        JPanel incomeLegend = createLegendItem("收入", new Color(230, 126, 34));
        JPanel expenseLegend = createLegendItem("支出", new Color(231, 76, 60));

        billLegendPanel.add(incomeLegend);
        billLegendPanel.add(expenseLegend);
        billChartWrapper.add(billLegendPanel, BorderLayout.SOUTH);

        billChartSection.add(billChartWrapper, BorderLayout.CENTER);

        mainContent.add(billChartSection);

        panel.add(mainContent, BorderLayout.CENTER);
        return panel;
    }

    /**
     * 创建统计卡片
     */
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setBackground(color);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);

        return card;
    }

    /**
     * 创建图例项
     */
    private JPanel createLegendItem(String text, Color color) {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        legend.setBackground(Color.WHITE);

        JPanel colorBox = new JPanel();
        colorBox.setPreferredSize(new Dimension(20, 3));
        colorBox.setBackground(color);

        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        legend.add(colorBox);
        legend.add(label);
        return legend;
    }

    /**
     * 显示管理员面板
     */
    private void showPanel(String panelName) {
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, panelName);
    }

    /**
     * 显示主面板
     */
    public void showMainPanel() { // 显示主面板方法
        CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
        cl.show(contentPanel, "main"); // 显示主面板
    }

    /**
     * 显示个人中心面板
     */
    public void showProfilePanel() { // 显示个人中心面板方法
        CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
        cl.show(contentPanel, "profile"); // 显示个人中心面板
    }

    /**
     * 显示注册面板
     */
    public void showRegisterPanel() { // 显示注册面板方法
        frame.remove(loginPanel); // 移除登录面板
        registerPanel.reset(); // 重置注册面板
        frame.add(registerPanel); // 添加注册面板
        frame.revalidate(); // 重新验证布局
        frame.repaint(); // 重新绘制
    }

    /**
     * 显示登录面板
     */
    public void showLoginPanel() { // 显示登录面板方法
        System.out.println("=== showLoginPanel() 被调用 ===");

        // 获取内容面板并清空
        frame.getContentPane().removeAll();

        // 添加登录面板
        frame.getContentPane().add(loginPanel);

        // 重新验证和绘制
        frame.getContentPane().revalidate();
        frame.getContentPane().repaint();

        // 保持主窗口大小不变
        frame.setSize(1280, 900);

        System.out.println("=== 登录面板已显示 ===");
    }

    /**
     * 返回主页界面
     */
    public void returnToMain() {
        // 重新创建访客用户并显示主页
        User guestUser = new User();
        guestUser.setId(0);
        guestUser.setUsername("guest");
        guestUser.setName("访客");
        guestUser.setRole("buyer");
        loginSuccess(guestUser);
    }
}