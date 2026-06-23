package com.office.shopping.controller;

import com.office.shopping.model.User;
import com.office.shopping.model.UserAvatar;
import com.office.shopping.dao.UserDAO;
import com.office.shopping.dao.UserAvatarDAO;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * 买家详情对话框（管理员版）
 */
public class BuyerDetailDialog extends JDialog {

    private User buyer;
    private UserDAO userDAO = new UserDAO();
    private UserAvatarDAO avatarDAO = new UserAvatarDAO();
    private MainController controller;

    public BuyerDetailDialog(JFrame parent, User buyer, MainController controller) {
        super(parent, "买家详情", true);
        this.buyer = buyer;
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setSize(500, 430);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 上方：信息和图片区域
        JPanel infoPanel = new JPanel(new BorderLayout(20, 0));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        infoPanel.setBackground(Color.WHITE);

        // 左侧：用户头像
        JPanel imagePanel = new JPanel();
        imagePanel.setBackground(new Color(245, 245, 245));
        imagePanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        imagePanel.setPreferredSize(new Dimension(120, 120));
        
        // 尝试加载用户头像
        UserAvatar avatar = avatarDAO.getAvatarByUserId(buyer.getId());
        if (avatar != null && avatar.getAvatarPath() != null) {
            String avatarPath = avatar.getAvatarPath();
            File imgFile = new File(avatarPath);
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(avatarPath);
                // 缩放图片
                Image img = icon.getImage().getScaledInstance(110, 110, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(img));
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                imageLabel.setVerticalAlignment(SwingConstants.CENTER);
                imagePanel.add(imageLabel);
            } else {
                addDefaultImage(imagePanel, "用户");
            }
        } else {
            addDefaultImage(imagePanel, "用户");
        }
        infoPanel.add(imagePanel, BorderLayout.WEST);

        // 右侧：买家信息
        JPanel detailPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        detailPanel.setBackground(Color.WHITE);

        detailPanel.add(new JLabel("用户名：", JLabel.RIGHT));
        detailPanel.add(new JLabel(buyer.getUsername(), JLabel.LEFT));

        detailPanel.add(new JLabel("用户ID：", JLabel.RIGHT));
        detailPanel.add(new JLabel(String.valueOf(buyer.getId()), JLabel.LEFT));

        detailPanel.add(new JLabel("真实姓名：", JLabel.RIGHT));
        detailPanel.add(new JLabel(buyer.getName() != null ? buyer.getName() : "-", JLabel.LEFT));

        detailPanel.add(new JLabel("状态：", JLabel.RIGHT));
        JLabel statusLabel = new JLabel(getStatusText(buyer.getStatus()));
        statusLabel.setForeground(getStatusColor(buyer.getStatus()));
        detailPanel.add(statusLabel);

        infoPanel.add(detailPanel, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.NORTH);

        // 中间：联系方式和积分
        JPanel contactPanel = new JPanel(new BorderLayout());
        contactPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        contactPanel.setBackground(Color.WHITE);
        
        JPanel contactGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        contactGrid.setBackground(Color.WHITE);
        
        contactGrid.add(new JLabel("邮箱：", JLabel.RIGHT));
        contactGrid.add(new JLabel(buyer.getEmail() != null ? buyer.getEmail() : "-", JLabel.LEFT));
        
        contactGrid.add(new JLabel("电话：", JLabel.RIGHT));
        contactGrid.add(new JLabel(buyer.getPhone() != null ? buyer.getPhone() : "-", JLabel.LEFT));
        
        contactPanel.add(contactGrid, BorderLayout.CENTER);
        add(contactPanel, BorderLayout.CENTER);

        // 下方：操作按钮区域
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        actionPanel.setBackground(Color.WHITE);

        JButton normalBtn = new JButton("设为正常");
        normalBtn.setBackground(new Color(39, 174, 96));
        normalBtn.setForeground(Color.WHITE);
        normalBtn.setBorderPainted(false);
        normalBtn.setPreferredSize(new Dimension(100, 35));
        normalBtn.addActionListener(e -> changeStatus("normal"));

        JButton abnormalBtn = new JButton("设为异常");
        abnormalBtn.setBackground(new Color(192, 57, 43));
        abnormalBtn.setForeground(Color.WHITE);
        abnormalBtn.setBorderPainted(false);
        abnormalBtn.setPreferredSize(new Dimension(100, 35));
        abnormalBtn.addActionListener(e -> changeStatus("abnormal"));

        JButton closeBtn = new JButton("关闭");
        closeBtn.setBackground(new Color(149, 165, 166));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBorderPainted(false);
        closeBtn.setPreferredSize(new Dimension(100, 35));
        closeBtn.addActionListener(e -> dispose());

        actionPanel.add(normalBtn);
        actionPanel.add(abnormalBtn);
        actionPanel.add(closeBtn);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private void addDefaultImage(JPanel panel, String text) {
        JLabel imageLabel = new JLabel(text);
        imageLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        imageLabel.setForeground(new Color(150, 150, 150));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        panel.add(imageLabel);
    }

    private void changeStatus(String newStatus) {
        boolean result = userDAO.updateUserStatus(buyer.getId(), newStatus);
        if (result) {
            JOptionPane.showMessageDialog(this, "状态修改成功！", "操作成功", JOptionPane.INFORMATION_MESSAGE);
            if (controller != null) {
                controller.refreshBuyerPanel();
            }
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "状态修改失败！", "操作失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getStatusText(String status) {
        switch (status) {
            case "normal": return "正常";
            case "abnormal": return "异常";
            default: return status;
        }
    }

    private Color getStatusColor(String status) {
        switch (status) {
            case "normal": return new Color(39, 174, 96);
            case "abnormal": return new Color(192, 57, 43);
            default: return Color.BLACK;
        }
    }
}