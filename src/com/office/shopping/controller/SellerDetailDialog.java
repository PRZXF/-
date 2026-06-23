package com.office.shopping.controller;

import com.office.shopping.model.User;
import com.office.shopping.model.UserAvatar;
import com.office.shopping.dao.UserDAO;
import com.office.shopping.dao.UserAvatarDAO;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * 商家详情对话框（管理员版）
 */
public class SellerDetailDialog extends JDialog {

    private User seller;
    private UserDAO userDAO = new UserDAO();
    private UserAvatarDAO avatarDAO = new UserAvatarDAO();
    private MainController controller;

    public SellerDetailDialog(JFrame parent, User seller, MainController controller) {
        super(parent, "商家详情", true);
        this.seller = seller;
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setSize(550, 480);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 上方：信息和图片区域
        JPanel infoPanel = new JPanel(new BorderLayout(20, 0));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        infoPanel.setBackground(Color.WHITE);

        // 左侧：店铺图片/头像
        JPanel imagePanel = new JPanel();
        imagePanel.setBackground(new Color(245, 245, 245));
        imagePanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        imagePanel.setPreferredSize(new Dimension(150, 150));
        
        // 尝试加载用户头像
        UserAvatar avatar = avatarDAO.getAvatarByUserId(seller.getId());
        if (avatar != null && avatar.getAvatarPath() != null) {
            String avatarPath = avatar.getAvatarPath();
            File imgFile = new File(avatarPath);
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(avatarPath);
                // 缩放图片
                Image img = icon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(img));
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                imageLabel.setVerticalAlignment(SwingConstants.CENTER);
                imagePanel.add(imageLabel);
            } else {
                addDefaultImage(imagePanel, "店铺");
            }
        } else {
            addDefaultImage(imagePanel, "店铺");
        }
        infoPanel.add(imagePanel, BorderLayout.WEST);

        // 右侧：商家信息
        JPanel detailPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        detailPanel.setBackground(Color.WHITE);

        detailPanel.add(new JLabel("店铺名称：", JLabel.RIGHT));
        detailPanel.add(new JLabel(seller.getUsername(), JLabel.LEFT));

        detailPanel.add(new JLabel("商家ID：", JLabel.RIGHT));
        detailPanel.add(new JLabel(String.valueOf(seller.getId()), JLabel.LEFT));

        detailPanel.add(new JLabel("店铺负责人：", JLabel.RIGHT));
        detailPanel.add(new JLabel(seller.getName() != null ? seller.getName() : "-", JLabel.LEFT));

        detailPanel.add(new JLabel("状态：", JLabel.RIGHT));
        JLabel statusLabel = new JLabel(getStatusText(seller.getStatus()));
        statusLabel.setForeground(getStatusColor(seller.getStatus()));
        detailPanel.add(statusLabel);

        detailPanel.add(new JLabel("邮箱：", JLabel.RIGHT));
        detailPanel.add(new JLabel(seller.getEmail() != null ? seller.getEmail() : "-", JLabel.LEFT));

        infoPanel.add(detailPanel, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.NORTH);

        // 中间：联系方式
        JPanel contactPanel = new JPanel(new BorderLayout());
        contactPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        contactPanel.setBackground(Color.WHITE);
        
        JPanel contactGrid = new JPanel(new GridLayout(1, 2, 10, 10));
        contactGrid.setBackground(Color.WHITE);
        
        contactGrid.add(new JLabel("联系电话：", JLabel.RIGHT));
        contactGrid.add(new JLabel(seller.getPhone() != null ? seller.getPhone() : "-", JLabel.LEFT));
        
        contactPanel.add(contactGrid, BorderLayout.CENTER);
        add(contactPanel, BorderLayout.CENTER);

        // 下方：操作按钮区域
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        actionPanel.setBackground(Color.WHITE);

        JButton approveBtn = new JButton("审核通过");
        approveBtn.setBackground(new Color(39, 174, 96));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.setBorderPainted(false);
        approveBtn.setPreferredSize(new Dimension(100, 35));
        approveBtn.addActionListener(e -> changeStatus("normal"));

        JButton rejectBtn = new JButton("拒绝审核");
        rejectBtn.setBackground(new Color(192, 57, 43));
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.setBorderPainted(false);
        rejectBtn.setPreferredSize(new Dimension(100, 35));
        rejectBtn.addActionListener(e -> changeStatus("abnormal"));

        JButton suspendBtn = new JButton("暂停营业");
        suspendBtn.setBackground(new Color(230, 126, 34));
        suspendBtn.setForeground(Color.WHITE);
        suspendBtn.setBorderPainted(false);
        suspendBtn.setPreferredSize(new Dimension(100, 35));
        suspendBtn.addActionListener(e -> changeStatus("suspended"));

        JButton closeBtn = new JButton("关闭");
        closeBtn.setBackground(new Color(149, 165, 166));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBorderPainted(false);
        closeBtn.setPreferredSize(new Dimension(100, 35));
        closeBtn.addActionListener(e -> dispose());

        actionPanel.add(approveBtn);
        actionPanel.add(rejectBtn);
        actionPanel.add(suspendBtn);
        actionPanel.add(closeBtn);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private void addDefaultImage(JPanel panel, String text) {
        JLabel imageLabel = new JLabel(text);
        imageLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        imageLabel.setForeground(new Color(150, 150, 150));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        panel.add(imageLabel);
    }

    private void changeStatus(String newStatus) {
        boolean result = userDAO.updateUserStatus(seller.getId(), newStatus);
        if (result) {
            JOptionPane.showMessageDialog(this, "状态修改成功！", "操作成功", JOptionPane.INFORMATION_MESSAGE);
            if (controller != null) {
                controller.refreshSellerPanel();
            }
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "状态修改失败！", "操作失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getStatusText(String status) {
        switch (status) {
            case "unverified": return "未审核";
            case "reviewing": return "审核中";
            case "normal": return "正常营业";
            case "abnormal": return "有异常";
            case "suspended": return "已暂停";
            default: return status;
        }
    }

    private Color getStatusColor(String status) {
        switch (status) {
            case "unverified": return new Color(230, 126, 34);
            case "reviewing": return new Color(52, 152, 219);
            case "normal": return new Color(39, 174, 96);
            case "abnormal": return new Color(192, 57, 43);
            case "suspended": return new Color(149, 165, 166);
            default: return Color.BLACK;
        }
    }
}