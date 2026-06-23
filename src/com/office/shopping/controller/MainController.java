package com.office.shopping.controller; // 声明包名

import com.office.shopping.model.User; // 导入用户模型类
import com.office.shopping.model.Product; // 导入商品模型类
import com.office.shopping.model.Order; // 导入订单模型类
import com.office.shopping.model.ExceptionRecord; // 导入异常记录模型类
import com.office.shopping.model.SysData; // 导入系统日志模型类
import com.office.shopping.service.UserService; // 导入用户服务类
import com.office.shopping.service.OrderService; // 导入订单服务类
import com.office.shopping.service.ExceptionRecordService; // 导入异常记录服务类
import com.office.shopping.dao.UserDAO; // 导入用户DAO
import com.office.shopping.dao.ProductDAO; // 导入商品DAO
import com.office.shopping.dao.OrderDAO; // 导入订单DAO
import com.office.shopping.dao.SysDataDAO; // 导入系统日志DAO
import com.office.shopping.controller.ProductDetailDialog; // 导入商品详情对话框
import com.office.shopping.controller.SellerDetailDialog; // 导入商家详情对话框
import com.office.shopping.controller.BuyerDetailDialog; // 导入买家详情对话框
import com.office.shopping.controller.AdminProductDetailDialog; // 导入管理员商品详情对话框
import com.office.shopping.controller.AdminOrderDetailDialog; // 导入管理员订单详情对话框
import com.office.shopping.controller.ButtonStyle; // 导入按钮样式工具类
import com.office.shopping.util.LocalStorage; // 导入本地存储工具类
import com.office.shopping.util.ActionLogger; // 导入操作日志工具类
import com.office.shopping.service.ExcelExporter; // 导入Excel导出工具类
import com.office.shopping.controller.TableSorter; // 导入表格排序工具类

import javax.swing.*; // 导入Swing组件包
import javax.swing.table.TableCellRenderer; // 导入表格单元格渲染器
import javax.swing.table.TableCellEditor; // 导入表格单元格编辑器
import javax.swing.table.DefaultTableModel; // 导入默认表格模型
import javax.swing.event.ChangeEvent; // 导入变更事件类
import java.awt.*; // 导入AWT组件包
import java.io.File; // 导入文件类
import java.awt.event.ActionEvent; // 导入动作事件类
import java.awt.event.ActionListener; // 导入动作事件监听器接口
import java.util.List; // 导入List接口
import java.util.ArrayList; // 导入ArrayList类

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
    private JButton reportButton; // 报表按钮
    private JButton buyerManageButton; // 买家管理按钮
    private JButton sellerManageButton; // 商家管理按钮
    private JButton productManageButton; // 商品管理按钮
    private JButton pointProductManageButton; // 积分商品管理按钮
    private JButton orderManageButton; // 订单管理按钮
    private JButton logManageButton; // 日志管理按钮
    private JButton carouselManageButton; // 轮播图管理按钮
    private JButton aiTrainingButton; // AI训练管理按钮

    /** 管理员面板 */
    private JPanel reportPanel; // 报表面板
    private JScrollPane chartScrollPane; // 用户图表滚动面板
    private JScrollPane billChartScrollPane; // 账单图表滚动面板
    private JPanel buyerManagePanel; // 买家管理面板
    private JPanel sellerManagePanel; // 商家管理面板
    private JPanel productManagePanel; // 商品管理面板
    private JPanel pointProductManagePanel; // 积分商品管理面板
    private JPanel orderManagePanel; // 订单管理面板
    private JPanel logManagePanel; // 日志管理面板

    /** 当前活动页面 */
    private String currentPage = "home"; // 当前页面标识

    /** 主容器面板引用 */
    private JPanel mainContainer; // 主容器面板

    /** 用户服务 */
    private UserService userService = new UserService(); // 用户服务

    /** 用户DAO */
    private UserDAO userDAO = new UserDAO(); // 用户DAO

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

        // 添加窗口关闭监听器
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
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
                    currentPage = "order"; // 更新当前页面
                    showOrdersPanel(); // 显示订单面板
                }
            });
            // 消息按钮事件（所有角色共用）
            messageButton.addActionListener(e -> {
                setActiveNav("message");
                currentPage = "message";
                showPanel("message");
            });
        } else if ("admin".equals(currentUser.getRole())) { // 用户角色为管理员
            // 管理员显示管理页面，不显示主页和个人中心

            reportButton = new JButton("报表");
            buyerManageButton = new JButton("买家管理");
            sellerManageButton = new JButton("商家管理");
            productManageButton = new JButton("商品管理");
            pointProductManageButton = new JButton("积分商品");
            orderManageButton = new JButton("订单管理");
            logManageButton = new JButton("日志管理");
            carouselManageButton = new JButton("轮播图管理");
            aiTrainingButton = new JButton("AI训练管理");

            ButtonStyle.setNavInactive(reportButton);
            ButtonStyle.setNavInactive(buyerManageButton);
            ButtonStyle.setNavInactive(sellerManageButton);
            ButtonStyle.setNavInactive(productManageButton);
            ButtonStyle.setNavInactive(pointProductManageButton);
            ButtonStyle.setNavInactive(orderManageButton);
            ButtonStyle.setNavInactive(logManageButton);
            ButtonStyle.setNavInactive(carouselManageButton);
            ButtonStyle.setNavInactive(aiTrainingButton);
            ButtonStyle.setNavInactive(messageButton);

            navigationPanel.add(reportButton);
            navigationPanel.add(buyerManageButton);
            navigationPanel.add(sellerManageButton);
            navigationPanel.add(productManageButton);
            navigationPanel.add(pointProductManageButton);
            navigationPanel.add(orderManageButton);
            navigationPanel.add(logManageButton);
            navigationPanel.add(carouselManageButton);
            navigationPanel.add(aiTrainingButton);
            navigationPanel.add(messageButton);

            // 报表按钮事件
            reportButton.addActionListener(e -> {
                setActiveNav("report");
                currentPage = "report";
                showPanel("report");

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

            // 买家管理按钮事件
            buyerManageButton.addActionListener(e -> {
                setActiveNav("buyerManage");
                currentPage = "buyerManage";
                showPanel("buyerManage");
            });

            // 商家管理按钮事件
            sellerManageButton.addActionListener(e -> {
                setActiveNav("sellerManage");
                currentPage = "sellerManage";
                showPanel("sellerManage");
            });

            // 商品管理按钮事件
            productManageButton.addActionListener(e -> {
                setActiveNav("productManage");
                currentPage = "productManage";
                showPanel("productManage");
            });

            // 积分商品管理按钮事件
            pointProductManageButton.addActionListener(e -> {
                setActiveNav("pointProductManage");
                currentPage = "pointProductManage";
                showPanel("pointProductManage");
            });

            // 订单管理按钮事件
            orderManageButton.addActionListener(e -> {
                setActiveNav("orderManage");
                currentPage = "orderManage";
                showPanel("orderManage");
            });

            // 日志管理按钮事件
            logManageButton.addActionListener(e -> {
                setActiveNav("logManage");
                currentPage = "logManage";
                showPanel("logManage");
            });

            // 轮播图管理按钮事件
            carouselManageButton.addActionListener(e -> {
                setActiveNav("carouselManage");
                currentPage = "carouselManage";
                showPanel("carouselManage");
            });

            // AI训练管理按钮事件
            aiTrainingButton.addActionListener(e -> {
                setActiveNav("aiTraining");
                currentPage = "aiTraining";
                showPanel("aiTraining");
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
                    currentPage = "cart"; // 更新当前页面
                    // 重新初始化购物车面板，确保数据最新
                    contentPanel.remove(cartPanel); // 移除旧购物车面板
                    cartPanel = new CartPanel(MainController.this, currentUser); // 创建新购物车面板
                    contentPanel.add(cartPanel, "cart"); // 添加到内容面板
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
        messagePanel = new MessagePanel(this, currentUser); // 创建消息面板

        // 创建个人中心面板
        profilePanel = new ProfilePanel(this, currentUser); // 创建个人中心面板

        // 创建管理员面板
        JPanel reportContentPanel = createReportPanel(); // 报表面板使用自定义面板
        // 将报表面板包装在滚动面板中
        JScrollPane reportScrollPane = new JScrollPane(reportContentPanel);
        reportScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        reportScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        buyerManagePanel = createAdminPanel("买家管理");
        sellerManagePanel = createAdminPanel("商家管理");
        productManagePanel = createAdminPanel("商品管理");
        pointProductManagePanel = new PointProductManagePanel(this); // 创建积分商品管理面板
        orderManagePanel = createOrderManagePanel();
        logManagePanel = createAdminPanel("日志管理");
        JPanel carouselManagePanel = new CarouselPanel(this); // 创建轮播图管理面板
        JPanel aiTrainingPanel = new AITrainingPanel(this); // 创建AI训练管理面板

        // 将面板添加到内容面板
        contentPanel.add(mainPanel, "main"); // 添加主面板
        contentPanel.add(messagePanel, "message"); // 添加消息面板
        contentPanel.add(cartPanel, "cart"); // 添加购物车面板
        contentPanel.add(profilePanel, "profile"); // 添加个人中心面板
        contentPanel.add(reportScrollPane, "report"); // 添加报表面板
        contentPanel.add(buyerManagePanel, "buyerManage"); // 添加买家管理面板
        contentPanel.add(sellerManagePanel, "sellerManage"); // 添加商家管理面板
        contentPanel.add(productManagePanel, "productManage"); // 添加商品管理面板
        contentPanel.add(pointProductManagePanel, "pointProductManage"); // 添加积分商品管理面板
        contentPanel.add(orderManagePanel, "orderManage"); // 添加订单管理面板
        contentPanel.add(logManagePanel, "logManage"); // 添加日志管理面板
        contentPanel.add(carouselManagePanel, "carouselManage"); // 添加轮播图管理面板
        contentPanel.add(aiTrainingPanel, "aiTraining"); // 添加AI训练管理面板

        // 显示主面板
        CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
        if ("admin".equals(currentUser.getRole())) {
            cl.show(contentPanel, "report"); // 管理员默认显示报表面板
            setActiveNav("report");
            currentPage = "report";
        } else {
            cl.show(contentPanel, "main"); // 其他用户显示主面板
        }

        // 事件监听器
        homeButton.addActionListener(new ActionListener() { // 添加主页按钮事件
            @Override
            public void actionPerformed(ActionEvent e) { // 点击事件处理
                setActiveNav("home"); // 设置活动导航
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
                currentPage = "message"; // 更新当前页面
                // 使用新的消息面板
                contentPanel.remove(messagePanel); // 移除旧消息面板
                messagePanel = new MessagePanel(MainController.this, currentUser); // 创建新消息面板
                contentPanel.add(messagePanel, "message"); // 添加到内容面板
                CardLayout cl = (CardLayout) contentPanel.getLayout(); // 获取卡片布局
                cl.show(contentPanel, "message"); // 显示消息面板
            }
        });

        profileButton.addActionListener(new ActionListener() { // 添加个人中心按钮事件
            @Override
            public void actionPerformed(ActionEvent e) { // 点击事件处理
                setActiveNav("profile"); // 设置活动导航
                currentPage = "profile"; // 更新当前页面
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
        // 记录退出日志
        if (currentUser != null) {
            ActionLogger.logLogout(currentUser);
        }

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
        if (reportButton != null)
            ButtonStyle.setNavInactive(reportButton);
        if (buyerManageButton != null)
            ButtonStyle.setNavInactive(buyerManageButton);
        if (sellerManageButton != null)
            ButtonStyle.setNavInactive(sellerManageButton);
        if (productManageButton != null)
            ButtonStyle.setNavInactive(productManageButton);
        if (orderManageButton != null)
            ButtonStyle.setNavInactive(orderManageButton);
        if (logManageButton != null)
            ButtonStyle.setNavInactive(logManageButton);
        if (carouselManageButton != null)
            ButtonStyle.setNavInactive(carouselManageButton);
        if (aiTrainingButton != null)
            ButtonStyle.setNavInactive(aiTrainingButton);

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
            case "report":
                if (reportButton != null)
                    ButtonStyle.setNavActive(reportButton);
                break;
            case "buyerManage":
                if (buyerManageButton != null)
                    ButtonStyle.setNavActive(buyerManageButton);
                break;
            case "sellerManage":
                if (sellerManageButton != null)
                    ButtonStyle.setNavActive(sellerManageButton);
                break;
            case "productManage":
                if (productManageButton != null)
                    ButtonStyle.setNavActive(productManageButton);
                break;
            case "orderManage":
                if (orderManageButton != null)
                    ButtonStyle.setNavActive(orderManageButton);
                break;
            case "logManage":
                if (logManageButton != null)
                    ButtonStyle.setNavActive(logManageButton);
                break;
            case "carouselManage":
                if (carouselManageButton != null)
                    ButtonStyle.setNavActive(carouselManageButton);
                break;
            case "aiTraining":
                if (aiTrainingButton != null)
                    ButtonStyle.setNavActive(aiTrainingButton);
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

        // 根据标题创建不同的内容面板
        JPanel contentPanelInner;
        switch (title) {
            case "预处理":
                contentPanelInner = createPreProcessContent();
                break;
            case "买家管理":
                contentPanelInner = createBuyerManageContent();
                break;
            case "商家管理":
                contentPanelInner = createSellerManageContent();
                break;
            case "商品管理":
                contentPanelInner = createAdminProductManageContent();
                break;
            case "日志管理":
                contentPanelInner = createLogManageContent();
                break;
            default:
                contentPanelInner = new JPanel();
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
        }

        panel.add(contentPanelInner, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建预处理内容面板
     */
    private JPanel createPreProcessContent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 上部统计卡片区域
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 20, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        // 获取统计数据
        ProductDAO productDAO = new ProductDAO();
        int productNeedReview = productDAO.getProductCountNeedReview();

        int[] buyerStats = userDAO.getUserStatusStats("buyer");
        int buyerAbnormal = buyerStats[3]; // 异常买家数

        int[] sellerStats = userDAO.getUserStatusStats("seller");
        int sellerAbnormal = sellerStats[3]; // 异常商家数
        int sellerUnverified = sellerStats[1]; // 未审核商家数（商家申请数）
        int sellerReviewing = sellerStats[2]; // 审核中商家数
        int sellerApplications = sellerUnverified + sellerReviewing; // 商家申请总数

        // 获取异常记录数量（商家申请记录）
        ExceptionRecordService exceptionService = new ExceptionRecordService();
        List<ExceptionRecord> exceptionRecords = exceptionService.getAllExceptionRecords();
        int exceptionCount = exceptionRecords.size();

        // 创建统计卡片
        JPanel productCard = createStatusStatCard("待审核商品", String.valueOf(productNeedReview), new Color(52, 152, 219));
        JPanel buyerAbnormalCard = createStatusStatCard("买家异常", String.valueOf(buyerAbnormal), new Color(231, 76, 60));
        JPanel sellerAbnormalCard = createStatusStatCard("商家异常", String.valueOf(sellerAbnormal),
                new Color(230, 126, 34));
        JPanel sellerApplicationCard = createStatusStatCard("商家申请", String.valueOf(sellerApplications),
                new Color(46, 204, 113));
        JPanel exceptionCard = createStatusStatCard("异常记录", String.valueOf(exceptionCount), new Color(155, 89, 182));

        statsPanel.add(productCard);
        statsPanel.add(buyerAbnormalCard);
        statsPanel.add(sellerAbnormalCard);
        statsPanel.add(sellerApplicationCard);
        statsPanel.add(exceptionCard);

        panel.add(statsPanel, BorderLayout.NORTH);

        // 下部任务处理卡片列表区域
        JPanel taskListPanel = new JPanel();
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));
        taskListPanel.setBackground(Color.WHITE);
        taskListPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // 添加任务卡片
        if (productNeedReview > 0) {
            taskListPanel.add(createTaskCard("商品审核", "有 " + productNeedReview + " 件商品等待审核", "product_review"));
            taskListPanel.add(Box.createVerticalStrut(10));
        }

        if (buyerAbnormal > 0) {
            taskListPanel.add(createTaskCard("买家异常处理", "有 " + buyerAbnormal + " 个买家账户存在异常", "buyer_abnormal"));
            taskListPanel.add(Box.createVerticalStrut(10));
        }

        if (sellerAbnormal > 0) {
            taskListPanel.add(createTaskCard("商家异常处理", "有 " + sellerAbnormal + " 个商家账户存在异常", "seller_abnormal"));
            taskListPanel.add(Box.createVerticalStrut(10));
        }

        if (sellerApplications > 0) {
            taskListPanel.add(createTaskCard("商家申请审核", "有 " + sellerApplications + " 个商家申请等待审核", "seller_application"));
            taskListPanel.add(Box.createVerticalStrut(10));
        }

        if (exceptionCount > 0) {
            taskListPanel.add(createTaskCard("异常记录处理", "有 " + exceptionCount + " 条异常记录需要处理", "exception_handle"));
            taskListPanel.add(Box.createVerticalStrut(10));
        }

        // 如果没有任务，显示提示
        if (productNeedReview == 0 && buyerAbnormal == 0 && sellerAbnormal == 0 && sellerApplications == 0
                && exceptionCount == 0) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.setLayout(new BorderLayout());
            emptyPanel.setBackground(Color.WHITE);
            emptyPanel.setPreferredSize(new Dimension(Integer.MAX_VALUE, 50));

            JLabel emptyLabel = new JLabel("暂无待处理任务");
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            emptyLabel.setForeground(new Color(150, 150, 150));
            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            emptyPanel.add(emptyLabel, BorderLayout.CENTER);

            taskListPanel.add(emptyPanel);
        }

        // 包装在滚动面板中
        JScrollPane scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建任务处理卡片
     */
    private JPanel createTaskCard(String taskType, String info, String actionType) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        card.setPreferredSize(new Dimension(Integer.MAX_VALUE, 50));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        // 左侧任务类型
        JLabel typeLabel = new JLabel(taskType);
        typeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        typeLabel.setForeground(new Color(50, 50, 50));
        card.add(typeLabel, BorderLayout.WEST);

        // 中间信息
        JLabel infoLabel = new JLabel(info);
        infoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        infoLabel.setForeground(new Color(100, 100, 100));
        infoLabel.setHorizontalAlignment(JLabel.CENTER);
        card.add(infoLabel, BorderLayout.CENTER);

        // 右侧去处理按钮
        JButton actionButton = new JButton("去处理");
        actionButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        actionButton.setBackground(new Color(66, 153, 225));
        actionButton.setForeground(Color.WHITE);
        actionButton.setBorder(null);
        actionButton.setFocusPainted(false);
        actionButton.setPreferredSize(new Dimension(80, 30));
        actionButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 添加按钮事件
        actionButton.addActionListener(e -> {
            handleTaskAction(actionType);
        });

        card.add(actionButton, BorderLayout.EAST);

        return card;
    }

    /**
     * 处理任务按钮点击事件
     */
    private void handleTaskAction(String actionType) {
        switch (actionType) {
            case "product_review":
                // 跳转到商品管理页面
                setActiveNav("productManage");
                currentPage = "productManage";
                showPanel("productManage");
                break;
            case "buyer_abnormal":
                // 跳转到买家管理页面
                setActiveNav("buyerManage");
                currentPage = "buyerManage";
                showPanel("buyerManage");
                break;
            case "seller_abnormal":
            case "seller_application":
                // 跳转到商家管理页面
                setActiveNav("sellerManage");
                currentPage = "sellerManage";
                showPanel("sellerManage");
                break;
            case "exception_handle":
                // 显示异常记录列表对话框
                showExceptionRecordsDialog();
                break;
        }
    }

    /**
     * 显示异常记录列表对话框
     */
    private void showExceptionRecordsDialog() {
        JDialog dialog = new JDialog(frame, "异常记录列表", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout());

        // 获取异常记录
        ExceptionRecordService exceptionService = new ExceptionRecordService();
        List<ExceptionRecord> records = exceptionService.getAllExceptionRecords();

        // 列名
        String[] columnNames = { "异常ID", "异常类型", "异常时间", "关联商家ID", "关联买家ID", "关联商品ID", "关联订单ID", "操作" };

        // 数据
        Object[][] data = new Object[records.size()][8];
        for (int i = 0; i < records.size(); i++) {
            ExceptionRecord record = records.get(i);
            data[i][0] = record.getId();
            data[i][1] = record.getExceptionType();
            data[i][2] = record.getExceptionTime();
            data[i][3] = record.getSellerId() != null ? record.getSellerId() : "-";
            data[i][4] = record.getBuyerId() != null ? record.getBuyerId() : "-";
            data[i][5] = record.getProductId() != null ? record.getProductId() : "-";
            data[i][6] = record.getOrderId() != null ? record.getOrderId() : "-";
            data[i][7] = "查看详情";
        }

        // 创建表格
        JTable table = new JTable(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };
        table.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(245, 245, 245));

        // 设置操作列的按钮渲染器
        table.getColumn("操作").setCellRenderer(new ButtonCellRenderer());

        // 添加点击事件
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (col == 7 && row >= 0) {
                    int exceptionId = (int) table.getValueAt(row, 0);
                    ExceptionRecord record = exceptionService.getExceptionRecordById(exceptionId);
                    if (record != null) {
                        showExceptionDetailDialog(record);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane, BorderLayout.CENTER);

        // 底部按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("关闭");
        closeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        closeBtn.setBackground(new Color(66, 153, 225));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBorder(null);
        closeBtn.setPreferredSize(new Dimension(80, 30));
        closeBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    /**
     * 显示异常记录详情对话框
     */
    private void showExceptionDetailDialog(ExceptionRecord record) {
        JDialog dialog = new JDialog(frame, "异常记录详情", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题
        JLabel titleLabel = new JLabel("异常记录详情");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panel.add(titleLabel);

        // 异常类型
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typePanel.setBackground(Color.WHITE);
        typePanel.add(new JLabel("异常类型："));
        typePanel.add(new JLabel(record.getExceptionType()));
        panel.add(typePanel);
        panel.add(Box.createVerticalStrut(10));

        // 异常时间
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        timePanel.setBackground(Color.WHITE);
        timePanel.add(new JLabel("异常时间："));
        timePanel.add(new JLabel(record.getExceptionTime().toString()));
        panel.add(timePanel);
        panel.add(Box.createVerticalStrut(10));

        // 关联商家ID
        JPanel sellerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sellerPanel.setBackground(Color.WHITE);
        sellerPanel.add(new JLabel("关联商家ID："));
        sellerPanel.add(new JLabel(record.getSellerId() != null ? record.getSellerId().toString() : "无"));
        panel.add(sellerPanel);
        panel.add(Box.createVerticalStrut(10));

        // 关联买家ID
        JPanel buyerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buyerPanel.setBackground(Color.WHITE);
        buyerPanel.add(new JLabel("关联买家ID："));
        buyerPanel.add(new JLabel(record.getBuyerId() != null ? record.getBuyerId().toString() : "无"));
        panel.add(buyerPanel);
        panel.add(Box.createVerticalStrut(10));

        // 关联商品ID
        JPanel productPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        productPanel.setBackground(Color.WHITE);
        productPanel.add(new JLabel("关联商品ID："));
        productPanel.add(new JLabel(record.getProductId() != null ? record.getProductId().toString() : "无"));
        panel.add(productPanel);
        panel.add(Box.createVerticalStrut(10));

        // 关联订单ID
        JPanel orderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        orderPanel.setBackground(Color.WHITE);
        orderPanel.add(new JLabel("关联订单ID："));
        orderPanel.add(new JLabel(record.getOrderId() != null ? record.getOrderId().toString() : "无"));
        panel.add(orderPanel);
        panel.add(Box.createVerticalStrut(15));

        // 异常原因
        JPanel reasonPanel = new JPanel(new BorderLayout());
        reasonPanel.setBackground(Color.WHITE);
        JLabel reasonLabel = new JLabel("异常原因：");
        reasonLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        reasonPanel.add(reasonLabel, BorderLayout.NORTH);

        JTextArea reasonArea = new JTextArea(record.getExceptionReason());
        reasonArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        reasonArea.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setEditable(false);
        reasonArea.setPreferredSize(new Dimension(0, 120));
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        reasonScroll.setBorder(null);
        reasonPanel.add(reasonScroll, BorderLayout.CENTER);
        panel.add(reasonPanel);
        panel.add(Box.createVerticalStrut(20));

        // 操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton deleteBtn = new JButton("删除记录");
        deleteBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        deleteBtn.setBackground(new Color(192, 57, 43));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setBorder(null);
        deleteBtn.setPreferredSize(new Dimension(90, 30));
        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(dialog, "确定要删除这条异常记录吗？", "确认删除", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                ExceptionRecordService service = new ExceptionRecordService();
                service.deleteExceptionRecord(record.getId());
                JOptionPane.showMessageDialog(dialog, "记录已删除", "操作成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                // 刷新日志管理面板
                logManagePanel = createAdminPanel("日志管理");
                contentPanel.add(logManagePanel, "logManage");
                contentPanel.revalidate();
                contentPanel.repaint();
            }
        });

        JButton closeBtn = new JButton("关闭");
        closeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        closeBtn.setBackground(new Color(66, 153, 225));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBorder(null);
        closeBtn.setPreferredSize(new Dimension(80, 30));
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(deleteBtn);
        buttonPanel.add(closeBtn);
        panel.add(buttonPanel);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    /**
     * 创建报表面板
     */
    private JPanel createReportPanel() {
        System.out.println("=== createReportPanel 方法被调用 ===");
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

    /**
     * 创建商家管理面板内容
     */
    private JPanel createSellerManageContent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 统计卡片区域
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 15, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        int[] sellerStats = userDAO.getUserStatusStats("seller");
        statsPanel.add(createStatusStatCard("总商家", String.valueOf(sellerStats[0]), new Color(41, 128, 185), true));
        statsPanel.add(createStatusStatCard("未审核", String.valueOf(sellerStats[1]), new Color(230, 126, 34), true));
        statsPanel.add(createStatusStatCard("审核中", String.valueOf(sellerStats[2]), new Color(52, 152, 219), true));
        statsPanel.add(createStatusStatCard("有异常", String.valueOf(sellerStats[3]), new Color(192, 57, 43), true));
        statsPanel.add(createStatusStatCard("正常", String.valueOf(sellerStats[4]), new Color(39, 174, 96), true));

        panel.add(statsPanel, BorderLayout.NORTH);

        // 搜索和筛选区域
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(10, 20, 15, 20)));

        // 美化搜索框
        JTextField searchField = new JTextField(25);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchField.setText("搜索店铺名称...");
        searchField.setForeground(Color.GRAY);
        searchPanel.add(searchField);

        // 美化标签
        JLabel statusLabel = new JLabel("状态:");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        statusLabel.setForeground(new Color(80, 80, 80));
        searchPanel.add(statusLabel);

        // 美化下拉框
        String[] statusOptions = { "全部", "未审核", "审核中", "正常", "有异常" };
        JComboBox<String> statusCombo = new JComboBox<>(statusOptions);
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        statusCombo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        statusCombo.setBackground(Color.WHITE);
        searchPanel.add(statusCombo);

        // 美化查询按钮
        JButton searchBtn = new JButton("查询");
        searchBtn.setBackground(new Color(41, 128, 185));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorderPainted(false);
        searchBtn.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 1, true));
        searchBtn.setPreferredSize(new Dimension(80, 32));
        searchBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchPanel.add(searchBtn);

        // 添加分类统计卡片
        searchPanel.add(Box.createHorizontalStrut(20));
        searchPanel.add(createStatusStatCard("总商家", String.valueOf(sellerStats[0]), new Color(41, 128, 185)));
        searchPanel.add(createStatusStatCard("未审核", String.valueOf(sellerStats[1]), new Color(230, 126, 34)));
        searchPanel.add(createStatusStatCard("审核中", String.valueOf(sellerStats[2]), new Color(52, 152, 219)));
        searchPanel.add(createStatusStatCard("正常", String.valueOf(sellerStats[4]), new Color(39, 174, 96)));
        searchPanel.add(createStatusStatCard("有异常", String.valueOf(sellerStats[3]), new Color(192, 57, 43)));

        panel.add(searchPanel, BorderLayout.NORTH);

        // 商家列表区域（使用滚动面板）
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        // 分页参数（使用数组包装以在lambda中修改）
        final int pageSize = 50;
        final int[] currentPage = { 1 };
        final int[] totalPages = { 1 };
        final String[] currentKeyword = { "" };
        final String[] currentStatus = { "全部" };

        // 创建表格
        String[] columnNames = { "ID", "用户名", "店铺名称", "状态", "邮箱", "手机号", "操作" };
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        table.setRowHeight(30);

        // 设置操作列的按钮渲染器（根据状态显示不同颜色）
        table.getColumn("操作").setCellRenderer(new StatusButtonCellRenderer());

        // 启用表头点击排序功能
        TableSorter.enableSorting(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 340));
        listPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(listPanel, BorderLayout.CENTER);

        // 翻页区域
        JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pagePanel.setBackground(Color.WHITE);
        pagePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // 添加导出按钮
        JButton exportBtn = new JButton("导出Excel");
        exportBtn.setBackground(new Color(39, 174, 96));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setBorderPainted(false);
        exportBtn.setBorder(BorderFactory.createLineBorder(new Color(39, 174, 96), 1, true));
        exportBtn.setPreferredSize(new Dimension(100, 30));
        exportBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        exportBtn.addActionListener(e -> {
            ExcelExporter.exportToExcel(table, "商家列表");
        });

        JButton firstPageBtn = new JButton("首页");
        firstPageBtn.setBackground(new Color(245, 245, 245));
        firstPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton prevPageBtn = new JButton("上一页");
        prevPageBtn.setBackground(new Color(245, 245, 245));
        prevPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JLabel pageLabel = new JLabel("第 1 页 / 共 1 页");
        pageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));

        JButton nextPageBtn = new JButton("下一页");
        nextPageBtn.setBackground(new Color(245, 245, 245));
        nextPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton lastPageBtn = new JButton("末页");
        lastPageBtn.setBackground(new Color(245, 245, 245));
        lastPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        pagePanel.add(exportBtn);
        pagePanel.add(Box.createHorizontalStrut(20));
        pagePanel.add(firstPageBtn);
        pagePanel.add(prevPageBtn);
        pagePanel.add(pageLabel);
        pagePanel.add(nextPageBtn);
        pagePanel.add(lastPageBtn);

        panel.add(pagePanel, BorderLayout.SOUTH);

        // 加载数据方法
        Runnable loadData = () -> {
            tableModel.setRowCount(0);
            List<User> sellers;
            int totalCount;

            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索店铺名称...")) {
                // 搜索模式
                sellers = userDAO.searchUsers("seller", currentKeyword[0], currentPage[0], pageSize);
                totalCount = userDAO.searchUserCount("seller", currentKeyword[0]);
            } else if (!currentStatus[0].equals("全部")) {
                // 筛选模式
                String statusMap = mapStatus(currentStatus[0]);
                sellers = userDAO.getUsersByRoleAndStatusWithPage("seller", statusMap, currentPage[0], pageSize);
                totalCount = userDAO.getUserCountByRoleAndStatus("seller", statusMap);
            } else {
                // 普通模式
                sellers = userDAO.getUsersByRoleWithPage("seller", currentPage[0], pageSize);
                totalCount = userDAO.getUserCountByRole("seller");
            }

            totalPages[0] = (int) Math.ceil((double) totalCount / pageSize);
            if (totalPages[0] < 1)
                totalPages[0] = 1;

            for (User u : sellers) {
                Object[] row = {
                        u.getId(),
                        u.getUsername(),
                        u.getName(),
                        getStatusText(u.getStatus()),
                        u.getEmail(),
                        u.getPhone(),
                        "查看详情"
                };
                tableModel.addRow(row);
            }

            pageLabel.setText("第 " + currentPage[0] + " 页 / 共 " + totalPages[0] + " 页");

            // 更新翻页按钮状态
            firstPageBtn.setEnabled(currentPage[0] > 1);
            prevPageBtn.setEnabled(currentPage[0] > 1);
            nextPageBtn.setEnabled(currentPage[0] < totalPages[0]);
            lastPageBtn.setEnabled(currentPage[0] < totalPages[0]);
        };

        // 初始加载数据
        loadData.run();

        // 搜索框焦点事件（清除提示文字）
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (searchField.getText().equals("搜索店铺名称...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("搜索店铺名称...");
                    searchField.setForeground(Color.GRAY);
                }
            }
        });

        // 搜索按钮事件（商家管理带统计）
        searchBtn.addActionListener(e -> {
            currentKeyword[0] = searchField.getText();
            currentStatus[0] = (String) statusCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();

            // 统计功能
            int count = 0;
            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索店铺名称...")) {
                count = userDAO.searchUserCount("seller", currentKeyword[0]);
            } else if (!currentStatus[0].equals("全部")) {
                String statusMap = mapStatus(currentStatus[0]);
                count = userDAO.getUserCountByRoleAndStatus("seller", statusMap);
            } else {
                count = userDAO.getUserCountByRole("seller");
            }
            JOptionPane.showMessageDialog(null, "共找到 " + count + " 条记录", "统计结果", JOptionPane.INFORMATION_MESSAGE);
        });

        // 状态筛选事件
        statusCombo.addActionListener(e -> {
            currentStatus[0] = (String) statusCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();
        });

        // 翻页按钮事件
        firstPageBtn.addActionListener(e -> {
            currentPage[0] = 1;
            loadData.run();
        });

        prevPageBtn.addActionListener(e -> {
            if (currentPage[0] > 1) {
                currentPage[0]--;
                loadData.run();
            }
        });

        nextPageBtn.addActionListener(e -> {
            if (currentPage[0] < totalPages[0]) {
                currentPage[0]++;
                loadData.run();
            }
        });

        lastPageBtn.addActionListener(e -> {
            currentPage[0] = totalPages[0];
            loadData.run();
        });

        // 表格查看详情按钮点击事件
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.rowAtPoint(evt.getPoint());
                int col = table.columnAtPoint(evt.getPoint());
                if (col == 6 && row >= 0) {
                    int userId = (int) tableModel.getValueAt(row, 0);
                    User seller = userDAO.getUserById(userId);
                    if (seller != null) {
                        new SellerDetailDialog(frame, seller, MainController.this).setVisible(true);
                    }
                    loadData.run(); // 刷新数据
                }
            }
        });

        return panel;
    }

    /**
     * 映射状态显示值到数据库值
     */
    private String mapStatus(String displayStatus) {
        switch (displayStatus) {
            case "未审核":
                return "unverified";
            case "审核中":
                return "reviewing";
            case "正常":
                return "normal";
            case "有异常":
                return "abnormal";
            default:
                return displayStatus;
        }
    }

    /**
     * 创建买家管理面板内容
     */
    private JPanel createBuyerManageContent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 统计卡片区域
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 15, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        int[] buyerStats = userDAO.getUserStatusStats("buyer");
        statsPanel.add(createStatusStatCard("总买家", String.valueOf(buyerStats[0]), new Color(41, 128, 185)));
        statsPanel.add(createStatusStatCard("未审核", String.valueOf(buyerStats[1]), new Color(230, 126, 34)));
        statsPanel.add(createStatusStatCard("审核中", String.valueOf(buyerStats[2]), new Color(52, 152, 219)));
        statsPanel.add(createStatusStatCard("有异常", String.valueOf(buyerStats[3]), new Color(192, 57, 43)));
        statsPanel.add(createStatusStatCard("正常", String.valueOf(buyerStats[4]), new Color(39, 174, 96)));

        panel.add(statsPanel, BorderLayout.NORTH);

        // 搜索和筛选区域
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(10, 20, 15, 20)));

        // 美化搜索框
        JTextField searchField = new JTextField(25);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchField.setText("搜索用户名...");
        searchField.setForeground(Color.GRAY);
        searchPanel.add(searchField);

        // 美化标签
        JLabel statusLabel = new JLabel("状态:");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        statusLabel.setForeground(new Color(80, 80, 80));
        searchPanel.add(statusLabel);

        // 美化下拉框
        String[] statusOptions = { "全部", "正常", "有异常" };
        JComboBox<String> statusCombo = new JComboBox<>(statusOptions);
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        statusCombo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        statusCombo.setBackground(Color.WHITE);
        searchPanel.add(statusCombo);

        // 美化查询按钮
        JButton searchBtn = new JButton("查询");
        searchBtn.setBackground(new Color(41, 128, 185));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorderPainted(false);
        searchBtn.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 1, true));
        searchBtn.setPreferredSize(new Dimension(80, 32));
        searchBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchPanel.add(searchBtn);

        // 添加分类统计卡片
        searchPanel.add(Box.createHorizontalStrut(20));
        searchPanel.add(createStatusStatCard("总买家", String.valueOf(buyerStats[0]), new Color(41, 128, 185)));
        searchPanel.add(createStatusStatCard("正常", String.valueOf(buyerStats[4]), new Color(39, 174, 96)));
        searchPanel.add(createStatusStatCard("有异常", String.valueOf(buyerStats[3]), new Color(192, 57, 43)));

        panel.add(searchPanel, BorderLayout.NORTH);

        // 买家列表区域
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        // 分页参数（使用数组包装以在lambda中修改）
        final int pageSize = 50;
        final int[] currentPage = { 1 };
        final int[] totalPages = { 1 };
        final String[] currentKeyword = { "" };
        final String[] currentStatus = { "全部" };

        // 创建表格
        String[] columnNames = { "ID", "用户名", "姓名", "积分", "状态", "邮箱", "手机号", "操作" };
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        table.setRowHeight(35);

        // 美化表格表头
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(248, 249, 250));
        table.getTableHeader().setForeground(new Color(60, 60, 60));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(220, 220, 220)));

        // 美化表格边框
        table.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        table.setGridColor(new Color(220, 220, 220));

        // 设置表格选中行样式
        table.setSelectionBackground(new Color(200, 230, 255));
        table.setSelectionForeground(Color.BLACK);

        // 设置操作列的按钮渲染器（根据状态显示不同颜色）
        table.getColumn("操作").setCellRenderer(new StatusButtonCellRenderer());

        // 启用表头点击排序功能
        TableSorter.enableSorting(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 340));
        // 美化滚动面板边框
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
        listPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(listPanel, BorderLayout.CENTER);

        // 翻页区域
        JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pagePanel.setBackground(Color.WHITE);
        pagePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // 添加导出按钮
        JButton exportBtn = new JButton("导出Excel");
        exportBtn.setBackground(new Color(39, 174, 96));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setBorderPainted(false);
        exportBtn.setBorder(BorderFactory.createLineBorder(new Color(39, 174, 96), 1, true));
        exportBtn.setPreferredSize(new Dimension(100, 30));
        exportBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        exportBtn.addActionListener(e -> {
            ExcelExporter.exportToExcel(table, "买家列表");
        });

        JButton firstPageBtn = new JButton("首页");
        firstPageBtn.setBackground(new Color(245, 245, 245));
        firstPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton prevPageBtn = new JButton("上一页");
        prevPageBtn.setBackground(new Color(245, 245, 245));
        prevPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JLabel pageLabel = new JLabel("第 1 页 / 共 1 页");
        pageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));

        JButton nextPageBtn = new JButton("下一页");
        nextPageBtn.setBackground(new Color(245, 245, 245));
        nextPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton lastPageBtn = new JButton("末页");
        lastPageBtn.setBackground(new Color(245, 245, 245));
        lastPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        pagePanel.add(exportBtn);
        pagePanel.add(Box.createHorizontalStrut(20));
        pagePanel.add(firstPageBtn);
        pagePanel.add(prevPageBtn);
        pagePanel.add(pageLabel);
        pagePanel.add(nextPageBtn);
        pagePanel.add(lastPageBtn);

        panel.add(pagePanel, BorderLayout.SOUTH);

        // 加载数据方法
        Runnable loadData = () -> {
            tableModel.setRowCount(0);
            List<User> buyers;
            int totalCount;

            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索用户名...")) {
                // 搜索模式
                buyers = userDAO.searchUsers("buyer", currentKeyword[0], currentPage[0], pageSize);
                totalCount = userDAO.searchUserCount("buyer", currentKeyword[0]);
            } else if (!currentStatus[0].equals("全部")) {
                // 筛选模式
                String statusMap = mapStatus(currentStatus[0]);
                buyers = userDAO.getUsersByRoleAndStatusWithPage("buyer", statusMap, currentPage[0], pageSize);
                totalCount = userDAO.getUserCountByRoleAndStatus("buyer", statusMap);
            } else {
                // 普通模式
                buyers = userDAO.getUsersByRoleWithPage("buyer", currentPage[0], pageSize);
                totalCount = userDAO.getUserCountByRole("buyer");
            }

            totalPages[0] = (int) Math.ceil((double) totalCount / pageSize);
            if (totalPages[0] < 1)
                totalPages[0] = 1;

            for (User u : buyers) {
                Object[] row = {
                        u.getId(),
                        u.getUsername(),
                        u.getName(),
                        u.getPoints(),
                        getStatusText(u.getStatus()),
                        u.getEmail(),
                        u.getPhone(),
                        "查看详情"
                };
                tableModel.addRow(row);
            }

            pageLabel.setText("第 " + currentPage[0] + " 页 / 共 " + totalPages[0] + " 页");

            // 更新翻页按钮状态
            firstPageBtn.setEnabled(currentPage[0] > 1);
            prevPageBtn.setEnabled(currentPage[0] > 1);
            nextPageBtn.setEnabled(currentPage[0] < totalPages[0]);
            lastPageBtn.setEnabled(currentPage[0] < totalPages[0]);
        };

        // 初始加载数据
        loadData.run();

        // 搜索框焦点事件（清除提示文字）
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (searchField.getText().equals("搜索用户名...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("搜索用户名...");
                    searchField.setForeground(Color.GRAY);
                }
            }
        });

        // 搜索按钮事件（买家管理带统计）
        searchBtn.addActionListener(e -> {
            currentKeyword[0] = searchField.getText();
            currentStatus[0] = (String) statusCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();

            // 统计功能
            int count = 0;
            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索用户名...")) {
                count = userDAO.searchUserCount("buyer", currentKeyword[0]);
            } else if (!currentStatus[0].equals("全部")) {
                String statusMap = mapStatus(currentStatus[0]);
                count = userDAO.getUserCountByRoleAndStatus("buyer", statusMap);
            } else {
                count = userDAO.getUserCountByRole("buyer");
            }
            JOptionPane.showMessageDialog(null, "共找到 " + count + " 条记录", "统计结果", JOptionPane.INFORMATION_MESSAGE);
        });

        // 状态筛选事件
        statusCombo.addActionListener(e -> {
            currentStatus[0] = (String) statusCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();
        });

        // 翻页按钮事件
        firstPageBtn.addActionListener(e -> {
            currentPage[0] = 1;
            loadData.run();
        });

        prevPageBtn.addActionListener(e -> {
            if (currentPage[0] > 1) {
                currentPage[0]--;
                loadData.run();
            }
        });

        nextPageBtn.addActionListener(e -> {
            if (currentPage[0] < totalPages[0]) {
                currentPage[0]++;
                loadData.run();
            }
        });

        lastPageBtn.addActionListener(e -> {
            currentPage[0] = totalPages[0];
            loadData.run();
        });

        // 表格查看详情按钮点击事件
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.rowAtPoint(evt.getPoint());
                int col = table.columnAtPoint(evt.getPoint());
                if (col == 7 && row >= 0) {
                    int userId = (int) tableModel.getValueAt(row, 0);
                    User buyer = userDAO.getUserById(userId);
                    if (buyer != null) {
                        new BuyerDetailDialog(frame, buyer, MainController.this).setVisible(true);
                    }
                    loadData.run(); // 刷新数据
                }
            }
        });

        return panel;
    }

    /**
     * 创建管理员商品管理面板内容
     */
    private JPanel createAdminProductManageContent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 数据访问对象
        ProductDAO productDAO = new ProductDAO();
        List<Product> allProducts = productDAO.getAllProductsBySellerId(0); // 获取所有商品（seller_id=0表示不限制）

        // 统计各状态商品数量
        int total = allProducts.size();
        int preSale = 0, onShelf = 0, outOfStock = 0, offShelf = 0, forbidden = 0, unreviewed = 0, underReview = 0;
        for (Product p : allProducts) {
            String status = p.getStatus();
            if ("预售".equals(status))
                preSale++;
            else if ("上架".equals(status))
                onShelf++;
            else if ("缺货".equals(status))
                outOfStock++;
            else if ("下架".equals(status))
                offShelf++;
            else if ("禁止售卖".equals(status))
                forbidden++;
            else if ("未审核".equals(status))
                unreviewed++;
            else if ("审核中".equals(status))
                underReview++;
        }

        // 搜索和筛选区域
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JTextField searchField = new JTextField(20);
        searchField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchField.setText("搜索商品名称...");
        searchField.setForeground(Color.GRAY);
        searchPanel.add(searchField);

        searchPanel.add(new JLabel("状态:"));
        String[] statusOptions = { "全部", "未审核", "审核中", "上架", "预售", "缺货", "下架", "禁止售卖" };
        JComboBox<String> statusCombo = new JComboBox<>(statusOptions);
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchPanel.add(statusCombo);

        JButton searchBtn = new JButton("查询");
        searchBtn.setBackground(new Color(41, 128, 185));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorderPainted(false);
        searchPanel.add(searchBtn);

        // 添加分类统计卡片
        searchPanel.add(Box.createHorizontalStrut(20));
        searchPanel.add(createStatusStatCard("总商品", String.valueOf(total), new Color(41, 128, 185)));
        searchPanel.add(createStatusStatCard("上架", String.valueOf(onShelf), new Color(39, 174, 96)));
        searchPanel.add(createStatusStatCard("预售", String.valueOf(preSale), new Color(156, 39, 176)));
        searchPanel.add(createStatusStatCard("缺货", String.valueOf(outOfStock), new Color(100, 100, 100)));

        // 分页参数（使用数组包装以在lambda中修改）
        final int pageSize = 50;
        final int[] currentPage = { 1 };
        final int[] totalPages = { 1 };
        final String[] currentKeyword = { "" };
        final String[] currentStatus = { "全部" };

        // 视图切换区域（使用CardLayout管理卡片视图和表格视图）
        JPanel viewSwitchPanel = new JPanel();
        CardLayout viewLayout = new CardLayout();
        viewSwitchPanel.setLayout(viewLayout);

        // 商品列表区域（卡片视图，每行3个）
        JPanel cardListPanel = new JPanel();
        cardListPanel.setBackground(Color.WHITE);
        cardListPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        // 快捷操作按钮（只保留视图切换按钮）
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        JButton viewSwitchBtn = new JButton("切换到卡片视图");
        viewSwitchBtn.setBackground(new Color(41, 128, 185));
        viewSwitchBtn.setForeground(Color.WHITE);
        viewSwitchBtn.setBorderPainted(false);
        actionPanel.add(viewSwitchBtn);

        // 将搜索面板添加到主面板的上方
        panel.add(searchPanel, BorderLayout.NORTH);

        // 创建内容区域（包含操作按钮和视图切换）
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(actionPanel, BorderLayout.NORTH);
        contentPanel.add(viewSwitchPanel, BorderLayout.CENTER);

        panel.add(contentPanel, BorderLayout.CENTER);

        // 表格视图
        JPanel tablePanel = new JPanel();
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        // 创建表格列名
        String[] columnNames = { "商品ID", "商品名称", "价格", "库存", "状态", "商家ID", "操作" };
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable productTable = new JTable(tableModel);
        productTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        productTable.setRowHeight(30);
        productTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        productTable.getTableHeader().setBackground(new Color(245, 245, 245));
        productTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // 设置操作列的按钮渲染器（根据状态显示不同颜色）
        productTable.getColumn("操作").setCellRenderer(new StatusButtonCellRenderer());

        // 启用表头点击排序功能
        TableSorter.enableSorting(productTable);

        // 设置列宽度
        productTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        productTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        productTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        JScrollPane tableScrollPane = new JScrollPane(productTable);
        tableScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        tableScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        tableScrollPane.setPreferredSize(new Dimension(0, 360));
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        viewSwitchPanel.add(tablePanel, "tableView");

        // 翻页区域
        JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pagePanel.setBackground(Color.WHITE);
        pagePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // 添加导出按钮
        JButton exportBtn = new JButton("导出Excel");
        exportBtn.setBackground(new Color(39, 174, 96));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setBorderPainted(false);
        exportBtn.setBorder(BorderFactory.createLineBorder(new Color(39, 174, 96), 1, true));
        exportBtn.setPreferredSize(new Dimension(100, 30));
        exportBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        exportBtn.addActionListener(e -> {
            ExcelExporter.exportToExcel(productTable, "商品列表");
        });

        JButton firstPageBtn = new JButton("首页");
        firstPageBtn.setBackground(new Color(245, 245, 245));
        firstPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton prevPageBtn = new JButton("上一页");
        prevPageBtn.setBackground(new Color(245, 245, 245));
        prevPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JLabel pageLabel = new JLabel("第 1 页 / 共 1 页");
        pageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));

        JButton nextPageBtn = new JButton("下一页");
        nextPageBtn.setBackground(new Color(245, 245, 245));
        nextPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton lastPageBtn = new JButton("末页");
        lastPageBtn.setBackground(new Color(245, 245, 245));
        lastPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        pagePanel.add(exportBtn);
        pagePanel.add(Box.createHorizontalStrut(20));
        pagePanel.add(firstPageBtn);
        pagePanel.add(prevPageBtn);
        pagePanel.add(pageLabel);
        pagePanel.add(nextPageBtn);
        pagePanel.add(lastPageBtn);

        panel.add(pagePanel, BorderLayout.SOUTH);

        // 加载数据方法
        Runnable loadData = () -> {
            // 清空表格
            tableModel.setRowCount(0);

            List<Product> products;
            int totalCount;

            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索商品名称...")) {
                // 搜索模式
                products = productDAO.searchProducts(currentKeyword[0], currentPage[0], pageSize);
                totalCount = productDAO.searchProductCount(currentKeyword[0]);
            } else if (!currentStatus[0].equals("全部")) {
                // 筛选模式
                products = productDAO.getProductsByStatusWithPage(currentStatus[0], currentPage[0], pageSize);
                totalCount = productDAO.getProductCountByStatus(currentStatus[0]);
            } else {
                // 普通模式
                products = productDAO.getAllProductsWithPage(currentPage[0], pageSize);
                totalCount = productDAO.getProductCount();
            }

            totalPages[0] = (int) Math.ceil((double) totalCount / pageSize);
            if (totalPages[0] < 1)
                totalPages[0] = 1;

            // 更新表格数据
            for (Product p : products) {
                Object[] row = {
                        p.getId(),
                        p.getName(),
                        p.getPrice(),
                        p.getStock(),
                        p.getStatus(),
                        p.getSellerId(),
                        "查看详情"
                };
                tableModel.addRow(row);
            }

            // 更新卡片视图（仅在卡片视图模式下）
            cardListPanel.removeAll();
            cardListPanel.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0;
            gbc.weighty = 0;

            int col = 0;
            int row = 0;
            for (Product product : products) {
                JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(panel);
                JPanel adminProductCard = createAdminProductCard(product, parentFrame);

                gbc.gridx = col;
                gbc.gridy = row;
                cardListPanel.add(adminProductCard, gbc);

                col++;
                if (col >= 3) {
                    col = 0;
                    row++;
                }
            }
            cardListPanel.revalidate();
            cardListPanel.repaint();

            // 更新分页信息
            pageLabel.setText("第 " + currentPage[0] + " 页 / 共 " + totalPages[0] + " 页");

            // 更新翻页按钮状态
            firstPageBtn.setEnabled(currentPage[0] > 1);
            prevPageBtn.setEnabled(currentPage[0] > 1);
            nextPageBtn.setEnabled(currentPage[0] < totalPages[0]);
            lastPageBtn.setEnabled(currentPage[0] < totalPages[0]);
        };

        // 初始加载数据
        loadData.run();

        // 初始创建卡片视图
        cardListPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.weighty = 0;

        int col = 0;
        int row = 0;
        for (Product product : allProducts) {
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(panel);
            JPanel adminProductCard = createAdminProductCard(product, parentFrame);

            gbc.gridx = col;
            gbc.gridy = row;
            cardListPanel.add(adminProductCard, gbc);

            col++;
            if (col >= 3) {
                col = 0;
                row++;
            }
        }

        JScrollPane cardScrollPane = new JScrollPane(cardListPanel);
        cardScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        cardScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cardScrollPane.setPreferredSize(new Dimension(0, 360));
        viewSwitchPanel.add(cardScrollPane, "cardView");

        // 搜索框焦点事件（清除提示文字）
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (searchField.getText().equals("搜索商品名称...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("搜索商品名称...");
                    searchField.setForeground(Color.GRAY);
                }
            }
        });

        // 搜索按钮事件（商品管理带统计）
        searchBtn.addActionListener(e -> {
            currentKeyword[0] = searchField.getText();
            currentStatus[0] = (String) statusCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();

            // 统计功能
            int count = 0;
            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索商品名称...")) {
                count = productDAO.searchProductCount(currentKeyword[0]);
            } else if (!currentStatus[0].equals("全部")) {
                count = productDAO.getProductCountByStatus(currentStatus[0]);
            } else {
                count = productDAO.getAllProducts().size();
            }
            JOptionPane.showMessageDialog(null, "共找到 " + count + " 条记录", "统计结果", JOptionPane.INFORMATION_MESSAGE);
        });

        // 状态筛选事件
        statusCombo.addActionListener(e -> {
            currentStatus[0] = (String) statusCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();
        });

        // 翻页按钮事件
        firstPageBtn.addActionListener(e -> {
            currentPage[0] = 1;
            loadData.run();
        });

        prevPageBtn.addActionListener(e -> {
            if (currentPage[0] > 1) {
                currentPage[0]--;
                loadData.run();
            }
        });

        nextPageBtn.addActionListener(e -> {
            if (currentPage[0] < totalPages[0]) {
                currentPage[0]++;
                loadData.run();
            }
        });

        lastPageBtn.addActionListener(e -> {
            currentPage[0] = totalPages[0];
            loadData.run();
        });

        // 视图切换按钮事件（合并为一个按钮）
        viewSwitchBtn.addActionListener(e -> {
            if (viewSwitchBtn.getText().equals("切换到表格视图")) {
                viewLayout.show(viewSwitchPanel, "tableView");
                viewSwitchBtn.setText("切换到卡片视图");
            } else {
                viewLayout.show(viewSwitchPanel, "cardView");
                viewSwitchBtn.setText("切换到表格视图");
            }
        });

        // 表格点击事件（查看详情）
        productTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = productTable.rowAtPoint(evt.getPoint());
                int col = productTable.columnAtPoint(evt.getPoint());
                if (col == 6 && row >= 0) {
                    int productId = (int) tableModel.getValueAt(row, 0);
                    for (Product p : allProducts) {
                        if (p.getId() == productId) {
                            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(panel);
                            AdminProductDetailDialog dialog = new AdminProductDetailDialog(parentFrame, p,
                                    MainController.this);
                            dialog.setVisible(true);
                            loadData.run(); // 刷新数据
                            break;
                        }
                    }
                }
            }
        });

        return panel;
    }

    /**
     * 创建管理员商品卡片（新样式）
     */
    private JPanel createAdminProductCard(Product product, JFrame parentFrame) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        card.setPreferredSize(new Dimension(375, 200));
        card.setMaximumSize(new Dimension(375, 200));
        card.setMinimumSize(new Dimension(375, 200));

        // 状态标签（左上角）
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(Color.WHITE);

        String status = product.getStatus();
        JLabel statusLabel = new JLabel();
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 11));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setOpaque(true);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        switch (status) {
            case "未审核":
                statusLabel.setText("未审核");
                statusLabel.setBackground(new Color(128, 128, 128));
                break;
            case "审核中":
                statusLabel.setText("审核中");
                statusLabel.setBackground(new Color(52, 152, 219));
                break;
            case "预售":
                statusLabel.setText("预售");
                statusLabel.setBackground(new Color(156, 39, 176));
                break;
            case "上架":
                statusLabel.setText("上架");
                statusLabel.setBackground(new Color(39, 174, 96));
                break;
            case "缺货":
                statusLabel.setText("缺货");
                statusLabel.setBackground(new Color(100, 100, 100));
                break;
            case "下架":
                statusLabel.setText("下架");
                statusLabel.setBackground(new Color(150, 150, 150));
                break;
            case "禁止售卖":
                statusLabel.setText("禁止售卖");
                statusLabel.setBackground(new Color(192, 57, 43));
                break;
            default:
                statusLabel.setText("未知");
                statusLabel.setBackground(new Color(100, 100, 100));
        }
        statusPanel.add(statusLabel);
        card.add(statusPanel, BorderLayout.NORTH);

        // 内容区域
        JPanel contentPanel = new JPanel(new BorderLayout(10, 0));

        // 图片区域
        JPanel imagePanel = new JPanel();
        imagePanel.setBackground(new Color(245, 245, 245));
        imagePanel.setPreferredSize(new Dimension(130, 130));
        imagePanel.setLayout(new BorderLayout());

        // 尝试加载商品图片
        ImageIcon icon = null;
        String imagePath = product.getImage();
        String description = product.getDescription();

        // 如果数据库中有图片路径，直接使用
        if (imagePath != null && !imagePath.isEmpty()) {
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                icon = new ImageIcon(imagePath);
            }
        }

        // 如果数据库中的图片不存在，尝试通过描述或名称查找
        if (icon == null) {
            // 优先使用描述字段作为图片文件名
            if (description != null && !description.isEmpty()) {
                // 尝试PNG格式
                String pngPath = "img/goods/" + description + ".png";
                File pngFile = new File(pngPath);
                if (pngFile.exists()) {
                    icon = new ImageIcon(pngPath);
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

        // 如果所有方式都找不到图片，使用默认占位符
        if (icon != null) {
            // 缩放图片以适应区域大小
            Image img = icon.getImage().getScaledInstance(130, 130, Image.SCALE_SMOOTH);
            icon = new ImageIcon(img);
            JLabel imageLabel = new JLabel(icon);
            imageLabel.setHorizontalAlignment(JLabel.CENTER);
            imageLabel.setVerticalAlignment(JLabel.CENTER);
            imagePanel.add(imageLabel);
        } else {
            // 显示占位符
            JLabel imageLabel = new JLabel("商品图片");
            imageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            imageLabel.setForeground(new Color(150, 150, 150));
            imageLabel.setHorizontalAlignment(JLabel.CENTER);
            imageLabel.setVerticalAlignment(JLabel.CENTER);
            imagePanel.add(imageLabel);
        }
        contentPanel.add(imagePanel, BorderLayout.WEST);

        // 信息区域
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        // 商品名称
        String productName = product.getName();
        if (productName != null && productName.length() > 10) {
            productName = productName.substring(0, 10) + "...";
        }
        JLabel nameLabel = new JLabel(productName);
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(nameLabel);

        // 商家信息
        UserDAO userDAO = new UserDAO();
        User seller = userDAO.getUserById(product.getSellerId());
        String sellerName = seller != null ? seller.getName() : "未知商家";
        JLabel sellerLabel = new JLabel("商家: " + sellerName);
        sellerLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        sellerLabel.setForeground(new Color(100, 100, 100));
        sellerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(sellerLabel);

        // 价格和库存
        JPanel priceStockPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        priceStockPanel.setBackground(Color.WHITE);

        JLabel priceLabel = new JLabel("¥" + product.getPrice());
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        priceLabel.setForeground(new Color(244, 67, 54));
        priceStockPanel.add(priceLabel);

        JLabel stockLabel = new JLabel("库存: " + product.getStock());
        stockLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        stockLabel.setForeground(new Color(76, 175, 80));
        priceStockPanel.add(stockLabel);
        infoPanel.add(priceStockPanel);

        contentPanel.add(infoPanel, BorderLayout.CENTER);
        card.add(contentPanel, BorderLayout.CENTER);

        // 操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton viewBtn = new JButton("查看");
        viewBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        viewBtn.setBackground(new Color(52, 152, 219));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setBorderPainted(false);
        viewBtn.setPreferredSize(new Dimension(70, 30));

        JButton forbidBtn = new JButton();
        forbidBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        forbidBtn.setBorderPainted(false);
        forbidBtn.setPreferredSize(new Dimension(90, 30));

        if ("禁止售卖".equals(status)) {
            forbidBtn.setText("解除禁止");
            forbidBtn.setBackground(new Color(39, 174, 96));
            forbidBtn.setForeground(Color.WHITE);
        } else {
            forbidBtn.setText("禁止售卖");
            forbidBtn.setBackground(new Color(192, 57, 43));
            forbidBtn.setForeground(Color.WHITE);
        }

        // 按钮事件
        final int productId = product.getId();
        final String currentStatus = status;

        // 根据商品状态添加不同的操作按钮
        if ("审核中".equals(status)) {
            // 审核中：显示审核通过和审核不通过按钮
            JButton approveBtn = new JButton("审核通过");
            approveBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            approveBtn.setBackground(new Color(39, 174, 96));
            approveBtn.setForeground(Color.WHITE);
            approveBtn.setBorderPainted(false);
            approveBtn.setPreferredSize(new Dimension(90, 30));

            JButton rejectBtn = new JButton("审核不通过");
            rejectBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            rejectBtn.setBackground(new Color(192, 57, 43));
            rejectBtn.setForeground(Color.WHITE);
            rejectBtn.setBorderPainted(false);
            rejectBtn.setPreferredSize(new Dimension(90, 30));

            buttonPanel.add(viewBtn);
            buttonPanel.add(approveBtn);
            buttonPanel.add(rejectBtn);

            // 审核通过事件
            approveBtn.addActionListener(e -> {
                ProductDAO pDAO = new ProductDAO();
                pDAO.updateProductStatus(productId, "上架");
                JOptionPane.showMessageDialog(null, "商品已审核通过", "操作成功", JOptionPane.INFORMATION_MESSAGE);
                refreshProductManagePanel();
            });

            // 审核不通过事件
            rejectBtn.addActionListener(e -> {
                ProductDAO pDAO = new ProductDAO();
                pDAO.updateProductStatus(productId, "未审核");
                JOptionPane.showMessageDialog(null, "商品审核未通过", "操作成功", JOptionPane.INFORMATION_MESSAGE);
                refreshProductManagePanel();
            });
        } else if ("未审核".equals(status)) {
            // 未审核：显示提交审核按钮
            JButton submitBtn = new JButton("提交审核");
            submitBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            submitBtn.setBackground(new Color(52, 152, 219));
            submitBtn.setForeground(Color.WHITE);
            submitBtn.setBorderPainted(false);
            submitBtn.setPreferredSize(new Dimension(90, 30));

            buttonPanel.add(viewBtn);
            buttonPanel.add(submitBtn);

            // 提交审核事件
            submitBtn.addActionListener(e -> {
                ProductDAO pDAO = new ProductDAO();
                pDAO.updateProductStatus(productId, "审核中");
                JOptionPane.showMessageDialog(null, "商品已提交审核", "操作成功", JOptionPane.INFORMATION_MESSAGE);
                refreshProductManagePanel();
            });
        } else {
            // 其他状态：显示禁止/解除禁止按钮
            buttonPanel.add(viewBtn);
            buttonPanel.add(forbidBtn);

            forbidBtn.addActionListener(e -> {
                ProductDAO pDAO = new ProductDAO();
                String newStatus = "禁止售卖".equals(currentStatus) ? "上架" : "禁止售卖";
                pDAO.updateProductStatus(productId, newStatus);
                JOptionPane.showMessageDialog(null,
                        "商品已" + ("禁止售卖".equals(newStatus) ? "禁止售卖" : "解除禁止"),
                        "操作成功", JOptionPane.INFORMATION_MESSAGE);
                refreshProductManagePanel();
            });
        }

        card.add(buttonPanel, BorderLayout.SOUTH);

        // 查看按钮事件
        final Product currentProduct = product;
        viewBtn.addActionListener(e -> {
            ProductDetailDialog dialog = new ProductDetailDialog(parentFrame, currentProduct, currentUser,
                    MainController.this);
            dialog.setVisible(true);
        });

        return card;
    }

    /**
     * 刷新商品管理面板
     */
    public void refreshProductManagePanel() {
        productManagePanel = createAdminPanel("商品管理");
        contentPanel.add(productManagePanel, "productManage");
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * 刷新商家管理面板
     */
    public void refreshSellerPanel() {
        sellerManagePanel = createAdminPanel("商家管理");
        contentPanel.add(sellerManagePanel, "sellerManage");
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * 刷新买家管理面板
     */
    public void refreshBuyerPanel() {
        buyerManagePanel = createAdminPanel("买家管理");
        contentPanel.add(buyerManagePanel, "buyerManage");
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * 刷新订单管理面板
     */
    public void refreshOrderPanel() {
        orderManagePanel = createAdminPanel("订单管理");
        contentPanel.add(orderManagePanel, "orderManage");
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * 创建状态统计卡片
     */
    private JPanel createStatusStatCard(String title, String value, Color color) {
        return createStatusStatCard(title, value, color, false);
    }

    private JPanel createStatusStatCard(String title, String value, Color color, boolean small) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);

        // 根据是否小尺寸设置不同的边框和大小
        if (small) {
            // 小尺寸卡片
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            card.setPreferredSize(new Dimension(90, 50));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            titleLabel.setForeground(new Color(100, 100, 100));
            card.add(titleLabel, BorderLayout.NORTH);

            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
            valueLabel.setForeground(color);
            card.add(valueLabel, BorderLayout.WEST);

            // 添加图标区域
            JPanel iconPanel = new JPanel();
            iconPanel.setBackground(new Color(248, 249, 250));
            iconPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
            iconPanel.setPreferredSize(new Dimension(30, 30));

            JLabel iconLabel = new JLabel("●");
            iconLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
            iconLabel.setForeground(color);
            iconPanel.add(iconLabel);
            card.add(iconPanel, BorderLayout.EAST);
        } else {
            // 标准尺寸卡片
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)));
            card.setPreferredSize(new Dimension(140, 70));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            titleLabel.setForeground(new Color(100, 100, 100));
            card.add(titleLabel, BorderLayout.NORTH);

            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
            valueLabel.setForeground(color);
            card.add(valueLabel, BorderLayout.WEST);

            // 添加图标区域（使用简单的图形符号）
            JPanel iconPanel = new JPanel();
            iconPanel.setBackground(new Color(248, 249, 250));
            iconPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true));
            iconPanel.setPreferredSize(new Dimension(40, 40));

            // 使用简单的 Unicode 图形符号替代 emoji
            JLabel iconLabel = new JLabel("●");
            iconLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            iconLabel.setForeground(color);
            iconPanel.add(iconLabel);
            card.add(iconPanel, BorderLayout.EAST);
        }

        return card;
    }

    /**
     * 获取状态中文描述
     */
    private String getStatusText(String status) {
        if (status == null || status.isEmpty()) {
            return "未知";
        }
        switch (status) {
            case "unverified":
                return "未审核";
            case "reviewing":
                return "审核中";
            case "abnormal":
                return "有异常";
            case "normal":
                return "正常";
            default:
                return "未知";
        }
    }

    /**
     * 显示指定状态的商家列表
     */
    private void showSellerListByStatus(String status) {
        List<User> sellers = userDAO.getUsersByRoleAndStatus("seller", status);
        if (sellers.isEmpty()) {
            JOptionPane.showMessageDialog(null, "没有" + getStatusText(status) + "的商家", "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(getStatusText(status)).append("的商家列表:\n\n");
        for (User seller : sellers) {
            sb.append("ID: ").append(seller.getId())
                    .append(", 用户名: ").append(seller.getUsername())
                    .append(", 店铺名称: ").append(seller.getName())
                    .append(", 邮箱: ").append(seller.getEmail())
                    .append("\n");
        }

        JOptionPane.showMessageDialog(null, sb.toString(), "商家列表", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 状态操作对话框
     */
    private void showStatusDialog(User user) {
        JDialog dialog = new JDialog(frame, "修改状态", true);
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(frame);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("用户: " + user.getUsername());
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panel.add(titleLabel);

        String[] statuses = { "未审核", "审核中", "有异常", "正常" };
        String[] statusValues = { "unverified", "reviewing", "abnormal", "normal" };
        JComboBox<String> statusCombo = new JComboBox<>(statuses);

        // 设置当前状态
        String currentStatus = user.getStatus();
        for (int i = 0; i < statusValues.length; i++) {
            if (statusValues[i].equals(currentStatus)) {
                statusCombo.setSelectedIndex(i);
                break;
            }
        }

        panel.add(statusCombo);
        panel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton okBtn = new JButton("确定");
        okBtn.setBackground(new Color(230, 126, 34));
        okBtn.setForeground(Color.WHITE);
        okBtn.setBorderPainted(false);
        okBtn.addActionListener(e -> {
            int selectedIndex = statusCombo.getSelectedIndex();
            String newStatus = statusValues[selectedIndex];
            boolean success = userDAO.updateUserStatus(user.getId(), newStatus);
            if (success) {
                JOptionPane.showMessageDialog(dialog, "状态更新成功", "提示", JOptionPane.INFORMATION_MESSAGE);
                // 刷新面板
                refreshAdminPanels();
            } else {
                JOptionPane.showMessageDialog(dialog, "状态更新失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
            dialog.dispose();
        });

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setBackground(Color.WHITE);
        cancelBtn.setForeground(new Color(120, 120, 120));
        cancelBtn.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(okBtn);
        buttonPanel.add(cancelBtn);
        panel.add(buttonPanel);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    /**
     * 刷新管理员面板
     */
    private void refreshAdminPanels() {
        buyerManagePanel = createAdminPanel("买家管理");
        sellerManagePanel = createAdminPanel("商家管理");
        contentPanel.add(buyerManagePanel, "buyerManage");
        contentPanel.add(sellerManagePanel, "sellerManage");
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * 创建订单管理面板
     */
    private JPanel createOrderManagePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 标题栏
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BorderLayout());
        titlePanel.setBackground(new Color(245, 245, 245));
        titlePanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        JLabel titleLabel = new JLabel("订单管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        titlePanel.add(titleLabel, BorderLayout.WEST);

        // 订单统计
        OrderDAO orderDAO = new OrderDAO();
        int totalOrders = orderDAO.getOrderCount();
        int pendingPayment = orderDAO.getOrderCountByStatus("待付款");
        int pendingDelivery = orderDAO.getOrderCountByStatus("待发货");
        int shipped = orderDAO.getOrderCountByStatus("已发货");
        int delivered = orderDAO.getOrderCountByStatus("已送达");
        int completed = orderDAO.getOrderCountByStatus("已完成");

        // 搜索和筛选区域
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JTextField searchField = new JTextField(20);
        searchField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchField.setText("搜索订单ID/买家ID/卖家ID...");
        searchField.setForeground(Color.GRAY);
        searchPanel.add(searchField);

        searchPanel.add(new JLabel("状态:"));
        String[] statusOptions = { "全部", "待付款", "待发货", "已发货", "已送达", "已完成", "已取消", "已冻结" };
        JComboBox<String> statusCombo = new JComboBox<>(statusOptions);
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchPanel.add(statusCombo);

        JButton searchBtn = new JButton("查询");
        searchBtn.setBackground(new Color(41, 128, 185));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorderPainted(false);
        searchPanel.add(searchBtn);

        // 添加分类统计卡片
        searchPanel.add(Box.createHorizontalStrut(20));
        searchPanel.add(createStatusStatCard("总订单", String.valueOf(totalOrders), new Color(41, 128, 185)));
        searchPanel.add(createStatusStatCard("待付款", String.valueOf(pendingPayment), new Color(230, 126, 34)));
        searchPanel.add(createStatusStatCard("待发货", String.valueOf(pendingDelivery), new Color(52, 152, 219)));
        searchPanel.add(createStatusStatCard("已送达", String.valueOf(delivered), new Color(155, 89, 182)));
        searchPanel.add(createStatusStatCard("已完成", String.valueOf(completed), new Color(39, 174, 96)));

        // 将标题栏和搜索面板合并到顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(titlePanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);

        // 订单列表区域
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        // 分页参数（使用数组包装以在lambda中修改）
        final int pageSize = 50;
        final int[] currentPage = { 1 };
        final int[] totalPages = { 1 };
        final String[] currentKeyword = { "" };
        final String[] currentStatus = { "全部" };

        // 创建表格
        String[] columnNames = { "订单ID", "买家ID", "卖家ID", "订单金额", "订单日期", "订单状态", "操作" };
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable orderTable = new JTable(tableModel);
        orderTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        orderTable.setRowHeight(30);
        orderTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        orderTable.getTableHeader().setBackground(new Color(245, 245, 245));

        // 启用表头点击排序功能
        TableSorter.enableSorting(orderTable);

        // 设置操作列的按钮渲染器（根据状态显示不同颜色）
        orderTable.getColumn("操作").setCellRenderer(new StatusButtonCellRenderer());

        JScrollPane scrollPane = new JScrollPane(orderTable);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        listPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(listPanel, BorderLayout.CENTER);

        // 翻页区域
        JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pagePanel.setBackground(Color.WHITE);
        pagePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // 添加导出按钮
        JButton exportBtn = new JButton("导出Excel");
        exportBtn.setBackground(new Color(39, 174, 96));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setBorderPainted(false);
        exportBtn.setBorder(BorderFactory.createLineBorder(new Color(39, 174, 96), 1, true));
        exportBtn.setPreferredSize(new Dimension(100, 30));
        exportBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        exportBtn.addActionListener(e -> {
            ExcelExporter.exportToExcel(orderTable, "订单列表");
        });

        JButton firstPageBtn = new JButton("首页");
        firstPageBtn.setBackground(new Color(245, 245, 245));
        firstPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton prevPageBtn = new JButton("上一页");
        prevPageBtn.setBackground(new Color(245, 245, 245));
        prevPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JLabel pageLabel = new JLabel("第 1 页 / 共 1 页");
        pageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));

        JButton nextPageBtn = new JButton("下一页");
        nextPageBtn.setBackground(new Color(245, 245, 245));
        nextPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton lastPageBtn = new JButton("末页");
        lastPageBtn.setBackground(new Color(245, 245, 245));
        lastPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        pagePanel.add(exportBtn);
        pagePanel.add(Box.createHorizontalStrut(20));
        pagePanel.add(firstPageBtn);
        pagePanel.add(prevPageBtn);
        pagePanel.add(pageLabel);
        pagePanel.add(nextPageBtn);
        pagePanel.add(lastPageBtn);

        panel.add(pagePanel, BorderLayout.SOUTH);

        // 加载数据方法
        Runnable loadData = () -> {
            tableModel.setRowCount(0);
            List<Order> orders;
            int totalCount;

            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索订单ID/买家ID/卖家ID...")) {
                // 搜索模式
                orders = orderDAO.searchOrders(currentKeyword[0], currentPage[0], pageSize);
                totalCount = orderDAO.searchOrderCount(currentKeyword[0]);
            } else if (!currentStatus[0].equals("全部")) {
                // 筛选模式
                orders = orderDAO.getOrdersByStatusWithPage(currentStatus[0], currentPage[0], pageSize);
                totalCount = orderDAO.getOrderCountByStatus(currentStatus[0]);
            } else {
                // 普通模式
                orders = orderDAO.getAllOrdersWithPage(currentPage[0], pageSize);
                totalCount = orderDAO.getOrderCount();
            }

            totalPages[0] = (int) Math.ceil((double) totalCount / pageSize);
            if (totalPages[0] < 1)
                totalPages[0] = 1;

            for (Order order : orders) {
                Object[] row = {
                        order.getId(),
                        order.getBuyerId(),
                        order.getSellerId(),
                        order.getTotalAmount(),
                        order.getOrderDate(),
                        order.getStatus(),
                        "查看详情"
                };
                tableModel.addRow(row);
            }

            pageLabel.setText("第 " + currentPage[0] + " 页 / 共 " + totalPages[0] + " 页");

            // 更新翻页按钮状态
            firstPageBtn.setEnabled(currentPage[0] > 1);
            prevPageBtn.setEnabled(currentPage[0] > 1);
            nextPageBtn.setEnabled(currentPage[0] < totalPages[0]);
            lastPageBtn.setEnabled(currentPage[0] < totalPages[0]);
        };

        // 初始加载数据
        loadData.run();

        // 搜索框焦点事件
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (searchField.getText().equals("搜索订单ID/买家ID/卖家ID...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("搜索订单ID/买家ID/卖家ID...");
                    searchField.setForeground(Color.GRAY);
                }
            }
        });

        // 搜索按钮事件（订单管理带统计）
        searchBtn.addActionListener(e -> {
            currentKeyword[0] = searchField.getText();
            currentStatus[0] = (String) statusCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();

            // 统计功能
            int count = 0;
            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索订单ID/买家ID/卖家ID...")) {
                count = orderDAO.searchOrderCount(currentKeyword[0]);
            } else if (!currentStatus[0].equals("全部")) {
                count = orderDAO.getOrderCountByStatus(currentStatus[0]);
            } else {
                count = orderDAO.getOrderCount();
            }
            JOptionPane.showMessageDialog(null, "共找到 " + count + " 条记录", "统计结果", JOptionPane.INFORMATION_MESSAGE);
        });

        // 状态筛选事件
        statusCombo.addActionListener(e -> {
            currentStatus[0] = (String) statusCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();
        });

        // 翻页按钮事件
        firstPageBtn.addActionListener(e -> {
            currentPage[0] = 1;
            loadData.run();
        });

        prevPageBtn.addActionListener(e -> {
            if (currentPage[0] > 1) {
                currentPage[0]--;
                loadData.run();
            }
        });

        nextPageBtn.addActionListener(e -> {
            if (currentPage[0] < totalPages[0]) {
                currentPage[0]++;
                loadData.run();
            }
        });

        lastPageBtn.addActionListener(e -> {
            currentPage[0] = totalPages[0];
            loadData.run();
        });

        // 添加查看订单详情事件
        orderTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = orderTable.rowAtPoint(evt.getPoint());
                int col = orderTable.columnAtPoint(evt.getPoint());
                if (col == 6 && row >= 0) {
                    int orderId = (int) tableModel.getValueAt(row, 0);
                    int buyerId = (int) tableModel.getValueAt(row, 1);
                    int sellerId = (int) tableModel.getValueAt(row, 2);
                    double totalAmount = (double) tableModel.getValueAt(row, 3);
                    Object orderDateObj = tableModel.getValueAt(row, 4);
                    java.util.Date orderDate = orderDateObj instanceof java.util.Date ? (java.util.Date) orderDateObj
                            : null;
                    String status = (String) tableModel.getValueAt(row, 5);

                    Order order = new Order(orderId, buyerId, sellerId, totalAmount, orderDate, status);
                    JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(panel);
                    AdminOrderDetailDialog dialog = new AdminOrderDetailDialog(parentFrame, order, MainController.this);
                    dialog.setVisible(true);
                    loadData.run(); // 刷新数据
                }
            }
        });

        return panel;
    }

    /**
     * 创建日志管理内容面板
     */
    private JPanel createLogManageContent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // 日志统计
        SysDataDAO sysDataDAO = new SysDataDAO();
        int totalLogs = sysDataDAO.getSysDataCount();
        int registerCount = sysDataDAO.getSysDataCountByOperationType("注册");
        int addCount = sysDataDAO.getSysDataCountByOperationType("添加");
        int modifyCount = sysDataDAO.getSysDataCountByOperationType("修改");

        // 搜索和筛选区域
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JTextField searchField = new JTextField(20);
        searchField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchField.setText("搜索用户ID/表名...");
        searchField.setForeground(Color.GRAY);
        searchPanel.add(searchField);

        searchPanel.add(new JLabel("操作类型:"));
        String[] typeOptions = { "全部", "注册", "添加", "修改" };
        JComboBox<String> typeCombo = new JComboBox<>(typeOptions);
        typeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchPanel.add(typeCombo);

        JButton searchBtn = new JButton("查询");
        searchBtn.setBackground(new Color(41, 128, 185));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorderPainted(false);
        searchPanel.add(searchBtn);

        // 添加分类统计卡片
        searchPanel.add(Box.createHorizontalStrut(20));
        searchPanel.add(createStatusStatCard("总日志", String.valueOf(totalLogs), new Color(41, 128, 185)));
        searchPanel.add(createStatusStatCard("注册", String.valueOf(registerCount), new Color(39, 174, 96)));
        searchPanel.add(createStatusStatCard("添加", String.valueOf(addCount), new Color(52, 152, 219)));
        searchPanel.add(createStatusStatCard("修改", String.valueOf(modifyCount), new Color(156, 39, 176)));

        panel.add(searchPanel, BorderLayout.NORTH);

        // 日志列表区域
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        // 分页参数（使用数组包装以在lambda中修改）
        final int pageSize = 50;
        final int[] currentPage = { 1 };
        final int[] totalPages = { 1 };
        final String[] currentKeyword = { "" };
        final String[] currentType = { "全部" };

        // 创建表格
        String[] columnNames = { "ID", "操作时间", "用户ID", "操作表", "修改前数据", "修改后数据", "操作类型" };
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable logTable = new JTable(tableModel);
        logTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        logTable.setRowHeight(28);
        logTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        logTable.getTableHeader().setBackground(new Color(245, 245, 245));
        logTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // 启用表头点击排序功能
        TableSorter.enableSorting(logTable);

        // 设置列宽度
        logTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        logTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        logTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        logTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        logTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        logTable.getColumnModel().getColumn(5).setPreferredWidth(200);
        logTable.getColumnModel().getColumn(6).setPreferredWidth(60);

        JScrollPane scrollPane = new JScrollPane(logTable);
        scrollPane.setPreferredSize(new Dimension(0, 340));
        listPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(listPanel, BorderLayout.CENTER);

        // 翻页区域
        JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pagePanel.setBackground(Color.WHITE);
        pagePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // 添加导出按钮
        JButton exportBtn = new JButton("导出Excel");
        exportBtn.setBackground(new Color(39, 174, 96));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setBorderPainted(false);
        exportBtn.setBorder(BorderFactory.createLineBorder(new Color(39, 174, 96), 1, true));
        exportBtn.setPreferredSize(new Dimension(100, 30));
        exportBtn.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        exportBtn.addActionListener(e -> {
            ExcelExporter.exportToExcel(logTable, "日志列表");
        });

        JButton firstPageBtn = new JButton("首页");
        firstPageBtn.setBackground(new Color(245, 245, 245));
        firstPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton prevPageBtn = new JButton("上一页");
        prevPageBtn.setBackground(new Color(245, 245, 245));
        prevPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JLabel pageLabel = new JLabel("第 1 页 / 共 1 页");
        pageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));

        JButton nextPageBtn = new JButton("下一页");
        nextPageBtn.setBackground(new Color(245, 245, 245));
        nextPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JButton lastPageBtn = new JButton("末页");
        lastPageBtn.setBackground(new Color(245, 245, 245));
        lastPageBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        pagePanel.add(exportBtn);
        pagePanel.add(Box.createHorizontalStrut(20));
        pagePanel.add(firstPageBtn);
        pagePanel.add(prevPageBtn);
        pagePanel.add(pageLabel);
        pagePanel.add(nextPageBtn);
        pagePanel.add(lastPageBtn);

        panel.add(pagePanel, BorderLayout.SOUTH);

        // 加载数据方法
        Runnable loadData = () -> {
            tableModel.setRowCount(0);
            List<SysData> logs;
            int totalCount;

            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索用户ID/表名...")) {
                // 搜索模式
                logs = sysDataDAO.searchSysData(currentKeyword[0], currentPage[0], pageSize);
                totalCount = sysDataDAO.searchSysDataCount(currentKeyword[0]);
            } else if (!currentType[0].equals("全部")) {
                // 筛选模式
                logs = sysDataDAO.getSysDataByOperationTypeWithPage(currentType[0], currentPage[0], pageSize);
                totalCount = sysDataDAO.getSysDataCountByOperationType(currentType[0]);
            } else {
                // 普通模式
                logs = sysDataDAO.getAllSysDataWithPage(currentPage[0], pageSize);
                totalCount = sysDataDAO.getSysDataCount();
            }

            totalPages[0] = (int) Math.ceil((double) totalCount / pageSize);
            if (totalPages[0] < 1)
                totalPages[0] = 1;

            for (SysData log : logs) {
                String beforeData = log.getBeforeData();
                String afterData = log.getAfterData();
                // 截断过长的数据
                if (beforeData != null && beforeData.length() > 50) {
                    beforeData = beforeData.substring(0, 50) + "...";
                }
                if (afterData != null && afterData.length() > 50) {
                    afterData = afterData.substring(0, 50) + "...";
                }
                Object[] row = {
                        log.getId(),
                        log.getOperationTime(),
                        log.getUserId() != null ? log.getUserId() : "无",
                        log.getTableName(),
                        beforeData != null ? beforeData : "无",
                        afterData != null ? afterData : "无",
                        log.getOperationType()
                };
                tableModel.addRow(row);
            }

            pageLabel.setText("第 " + currentPage[0] + " 页 / 共 " + totalPages[0] + " 页");

            // 更新翻页按钮状态
            firstPageBtn.setEnabled(currentPage[0] > 1);
            prevPageBtn.setEnabled(currentPage[0] > 1);
            nextPageBtn.setEnabled(currentPage[0] < totalPages[0]);
            lastPageBtn.setEnabled(currentPage[0] < totalPages[0]);
        };

        // 初始加载数据
        loadData.run();

        // 搜索框焦点事件
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (searchField.getText().equals("搜索用户ID/表名...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("搜索用户ID/表名...");
                    searchField.setForeground(Color.GRAY);
                }
            }
        });

        // 搜索按钮事件（日志管理带统计）
        searchBtn.addActionListener(e -> {
            currentKeyword[0] = searchField.getText();
            currentType[0] = (String) typeCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();

            // 统计功能
            int count = 0;
            if (!currentKeyword[0].isEmpty() && !currentKeyword[0].equals("搜索用户ID/表名...")) {
                count = sysDataDAO.searchSysDataCount(currentKeyword[0]);
            } else if (!currentType[0].equals("全部")) {
                count = sysDataDAO.getSysDataCountByOperationType(currentType[0]);
            } else {
                count = sysDataDAO.getSysDataCount();
            }
            JOptionPane.showMessageDialog(null, "共找到 " + count + " 条记录", "统计结果", JOptionPane.INFORMATION_MESSAGE);
        });

        // 操作类型筛选事件
        typeCombo.addActionListener(e -> {
            currentType[0] = (String) typeCombo.getSelectedItem();
            currentPage[0] = 1;
            loadData.run();
        });

        // 翻页按钮事件
        firstPageBtn.addActionListener(e -> {
            currentPage[0] = 1;
            loadData.run();
        });

        prevPageBtn.addActionListener(e -> {
            if (currentPage[0] > 1) {
                currentPage[0]--;
                loadData.run();
            }
        });

        nextPageBtn.addActionListener(e -> {
            if (currentPage[0] < totalPages[0]) {
                currentPage[0]++;
                loadData.run();
            }
        });

        lastPageBtn.addActionListener(e -> {
            currentPage[0] = totalPages[0];
            loadData.run();
        });

        return panel;
    }

    /**
     * 表格按钮渲染器
     */
    private class ButtonCellRenderer extends JButton implements TableCellRenderer {
        public ButtonCellRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            setText((value == null) ? "" : value.toString());
            setBackground(new Color(230, 126, 34));
            setForeground(Color.WHITE);
            setBorderPainted(false);
            return this;
        }
    }

    /**
     * 状态按钮单元格渲染器
     * 根据状态返回不同颜色的按钮
     */
    private class StatusButtonCellRenderer extends JButton implements TableCellRenderer {
        public StatusButtonCellRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            setText((value == null) ? "" : value.toString());
            setForeground(Color.WHITE);
            setBorderPainted(false);
            setFont(new Font("微软雅黑", Font.PLAIN, 12));

            // 根据行数据中的状态列来设置按钮颜色
            // 假设状态在倒数第二列（操作列之前）
            int statusColumn = table.getColumnCount() - 2;
            Object status = table.getValueAt(row, statusColumn);

            Color bgColor = getStatusColor(status);
            setBackground(bgColor);

            return this;
        }

        private Color getStatusColor(Object status) {
            if (status == null) {
                return new Color(149, 165, 166); // 默认灰色
            }
            String statusStr = status.toString().toLowerCase();

            // 商家状态
            if (statusStr.equals("normal")) {
                return new Color(39, 174, 96); // 绿色-正常
            } else if (statusStr.equals("abnormal")) {
                return new Color(192, 57, 43); // 红色-异常
            } else if (statusStr.equals("suspended")) {
                return new Color(149, 165, 166); // 灰色-暂停
            } else if (statusStr.equals("unverified") || statusStr.equals("reviewing")) {
                return new Color(230, 126, 34); // 橙色-待审核
            }
            // 买家状态
            else if (statusStr.equals("active")) {
                return new Color(39, 174, 96); // 绿色-活跃
            }
            // 订单状态
            else if (statusStr.equals("completed")) {
                return new Color(39, 174, 96); // 绿色-已完成
            } else if (statusStr.equals("pending")) {
                return new Color(230, 126, 34); // 橙色-待确认
            } else if (statusStr.equals("cancelled")) {
                return new Color(149, 165, 166); // 灰色-已取消
            } else if (statusStr.equals("shipped")) {
                return new Color(52, 152, 219); // 蓝色-已发货
            } else if (statusStr.equals("confirmed")) {
                return new Color(155, 89, 182); // 紫色-已确认
            }
            // 商品状态
            else if (statusStr.equals("inactive")) {
                return new Color(149, 165, 166); // 灰色-下架
            }

            return new Color(149, 165, 166); // 默认灰色
        }
    }

    /**
     * 表格按钮编辑器
     */
    private class ButtonCellEditor implements TableCellEditor {
        private JButton button;
        private List<User> users;
        private int currentRow;
        private ChangeEvent changeEvent = null;

        public ButtonCellEditor(List<User> users) {
            this.users = users;
            button = new JButton();
            button.setBackground(new Color(230, 126, 34));
            button.setForeground(Color.WHITE);
            button.setBorderPainted(false);
            button.addActionListener(e -> {
                if (currentRow >= 0 && currentRow < users.size()) {
                    User user = users.get(currentRow);
                    showStatusDialog(user);
                }
                fireEditingStopped();
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                int column) {
            this.currentRow = row;
            button.setText((value == null) ? "" : value.toString());
            return button;
        }

        public Object getCellEditorValue() {
            return button.getText();
        }

        public boolean isCellEditable(java.util.EventObject anEvent) {
            return true;
        }

        public boolean shouldSelectCell(java.util.EventObject anEvent) {
            return true;
        }

        public boolean stopCellEditing() {
            fireEditingStopped();
            return true;
        }

        public void cancelCellEditing() {
            fireEditingCanceled();
        }

        public void addCellEditorListener(javax.swing.event.CellEditorListener l) {
            listenerList.add(javax.swing.event.CellEditorListener.class, l);
        }

        public void removeCellEditorListener(javax.swing.event.CellEditorListener l) {
            listenerList.remove(javax.swing.event.CellEditorListener.class, l);
        }

        protected void fireEditingStopped() {
            Object[] listeners = listenerList.getListenerList();
            for (int i = listeners.length - 2; i >= 0; i -= 2) {
                if (listeners[i] == javax.swing.event.CellEditorListener.class) {
                    if (changeEvent == null) {
                        changeEvent = new ChangeEvent(this);
                    }
                    ((javax.swing.event.CellEditorListener) listeners[i + 1]).editingStopped(changeEvent);
                }
            }
        }

        protected void fireEditingCanceled() {
            Object[] listeners = listenerList.getListenerList();
            for (int i = listeners.length - 2; i >= 0; i -= 2) {
                if (listeners[i] == javax.swing.event.CellEditorListener.class) {
                    if (changeEvent == null) {
                        changeEvent = new ChangeEvent(this);
                    }
                    ((javax.swing.event.CellEditorListener) listeners[i + 1]).editingCanceled(changeEvent);
                }
            }
        }

        private javax.swing.event.EventListenerList listenerList = new javax.swing.event.EventListenerList();
    }

    /**
     * 获取当前选中行
     */
    private int currentRow = -1;

    public int getCurrentRow() {
        return currentRow;
    }

    public void setCurrentRow(int currentRow) {
        this.currentRow = currentRow;
    }
}