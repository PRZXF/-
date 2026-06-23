package com.office.shopping.controller;

import com.office.shopping.model.Order;
import com.office.shopping.dao.OrderDAO;

import javax.swing.*;
import java.awt.*;

/**
 * 订单详情对话框（管理员版）
 */
public class AdminOrderDetailDialog extends JDialog {

    private Order order;
    private OrderDAO orderDAO = new OrderDAO();
    private MainController controller;

    public AdminOrderDetailDialog(JFrame parent, Order order, MainController controller) {
        super(parent, "订单详情", true);
        this.order = order;
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setSize(600, 480);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 上方：订单基本信息
        JPanel infoPanel = new JPanel(new BorderLayout(20, 0));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        infoPanel.setBackground(Color.WHITE);

        // 左侧：订单图标
        JPanel imagePanel = new JPanel();
        imagePanel.setBackground(new Color(245, 245, 245));
        imagePanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        imagePanel.setPreferredSize(new Dimension(100, 100));

        JLabel imageLabel = new JLabel("订单");
        imageLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        imageLabel.setForeground(new Color(150, 150, 150));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        imagePanel.add(imageLabel);
        infoPanel.add(imagePanel, BorderLayout.WEST);

        // 右侧：订单信息
        JPanel detailPanel = new JPanel();
        detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
        detailPanel.setBackground(Color.WHITE);

        // 订单号
        JPanel orderNoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        orderNoPanel.setBackground(Color.WHITE);
        JLabel orderNoLabel = new JLabel("订单编号：");
        orderNoLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        JLabel orderNoValue = new JLabel(String.valueOf(order.getId()));
        orderNoValue.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        orderNoPanel.add(orderNoLabel);
        orderNoPanel.add(orderNoValue);
        detailPanel.add(orderNoPanel);

        // 订单信息表格
        JPanel gridPanel = new JPanel(new GridLayout(4, 2, 15, 10));
        gridPanel.setBackground(Color.WHITE);

        gridPanel.add(new JLabel("买家ID：", JLabel.RIGHT));
        gridPanel.add(new JLabel(String.valueOf(order.getBuyerId()), JLabel.LEFT));

        gridPanel.add(new JLabel("商家ID：", JLabel.RIGHT));
        gridPanel.add(new JLabel(String.valueOf(order.getSellerId()), JLabel.LEFT));

        gridPanel.add(new JLabel("订单金额：", JLabel.RIGHT));
        JLabel priceLabel = new JLabel("¥" + String.format("%.2f", order.getTotalAmount()));
        priceLabel.setForeground(new Color(192, 57, 43));
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        gridPanel.add(priceLabel);

        gridPanel.add(new JLabel("订单状态：", JLabel.RIGHT));
        JLabel statusLabel = new JLabel(getStatusText(order.getStatus()));
        statusLabel.setForeground(getStatusColor(order.getStatus()));
        gridPanel.add(statusLabel);

        gridPanel.add(new JLabel("下单时间：", JLabel.RIGHT));
        gridPanel.add(new JLabel(order.getOrderDate() != null ? order.getOrderDate().toString() : "-", JLabel.LEFT));

        detailPanel.add(gridPanel);
        infoPanel.add(detailPanel, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.NORTH);

        // 中间：收货地址信息
        JPanel addressPanel = new JPanel(new BorderLayout());
        addressPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        addressPanel.setBackground(Color.WHITE);

        JLabel addressTitle = new JLabel("收货地址：");
        addressPanel.add(addressTitle, BorderLayout.NORTH);

        JTextArea addressArea = new JTextArea(
                order.getShippingAddress() != null ? order.getShippingAddress() : "暂无收货地址");
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setEditable(false);
        addressArea.setBackground(new Color(250, 250, 250));
        addressArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        addressArea.setPreferredSize(new Dimension(0, 60));
        addressPanel.add(new JScrollPane(addressArea), BorderLayout.CENTER);
        add(addressPanel, BorderLayout.CENTER);

        // 下方：操作按钮区域
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        actionPanel.setBackground(Color.WHITE);

        JButton freezeBtn = new JButton("冻结订单");
        freezeBtn.setBackground(new Color(230, 126, 34));
        freezeBtn.setForeground(Color.WHITE);
        freezeBtn.setBorderPainted(false);
        freezeBtn.setPreferredSize(new Dimension(100, 35));
        freezeBtn.addActionListener(e -> updateStatus("frozen"));

        JButton cancelBtn = new JButton("取消订单");
        cancelBtn.setBackground(new Color(192, 57, 43));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setPreferredSize(new Dimension(100, 35));
        cancelBtn.addActionListener(e -> updateStatus("cancelled"));

        JButton closeBtn = new JButton("关闭");
        closeBtn.setBackground(new Color(149, 165, 166));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBorderPainted(false);
        closeBtn.setPreferredSize(new Dimension(100, 35));
        closeBtn.addActionListener(e -> dispose());

        actionPanel.add(freezeBtn);
        actionPanel.add(cancelBtn);
        actionPanel.add(closeBtn);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private void updateStatus(String newStatus) {
        orderDAO.updateOrderStatus(order.getId(), newStatus);
        JOptionPane.showMessageDialog(this, "订单状态已更新为：" + getStatusText(newStatus), "操作成功",
                JOptionPane.INFORMATION_MESSAGE);
        if (controller != null) {
            controller.refreshOrderPanel();
        }
        dispose();
    }

    private String getStatusText(String status) {
        switch (status) {
            case "pending":
                return "待确认";
            case "confirmed":
                return "已确认";
            case "shipped":
                return "已发货";
            case "delivered":
                return "已送达";
            case "completed":
                return "已完成";
            case "cancelled":
                return "已取消";
            case "frozen":
                return "已冻结";
            default:
                return status;
        }
    }

    private Color getStatusColor(String status) {
        switch (status) {
            case "pending":
                return new Color(230, 126, 34);
            case "confirmed":
                return new Color(52, 152, 219);
            case "shipped":
                return new Color(41, 128, 185);
            case "completed":
                return new Color(39, 174, 96);
            case "cancelled":
                return new Color(149, 165, 166);
            case "frozen":
                return new Color(149, 165, 166);
            default:
                return Color.BLACK;
        }
    }
}