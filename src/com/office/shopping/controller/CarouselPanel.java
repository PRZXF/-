package com.office.shopping.controller;

import com.office.shopping.model.Carousel;
import com.office.shopping.service.CarouselService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.UUID;
import javax.imageio.ImageIO;

public class CarouselPanel extends JPanel {

    private CarouselService carouselService = new CarouselService();
    private JPanel cardsPanel;
    private MainController mainController;

    public CarouselPanel(MainController mainController) {
        this.mainController = mainController;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 235)));
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("轮播图管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 30, 30));
        headerPanel.add(titleLabel);

        add(headerPanel, BorderLayout.NORTH);

        cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridBagLayout());
        cardsPanel.setBackground(new Color(248, 248, 250));
        cardsPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);

        loadCarousels();
    }

    private void loadCarousels() {
        cardsPanel.removeAll();

        List<Carousel> carousels = carouselService.getAllCarousels();

        GridBagConstraints gbc = new GridBagConstraints();
        int cardsPerRow = 4;
        int count = 0;

        for (Carousel carousel : carousels) {
            addCarouselCard(carousel, gbc, count, cardsPerRow);
            count++;
        }

        addAddCard(gbc, count, cardsPerRow);

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private void addCarouselCard(Carousel carousel, GridBagConstraints gbc, int count, int cardsPerRow) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(280, 280));
        card.setMaximumSize(new Dimension(280, 280));
        card.setMinimumSize(new Dimension(280, 280));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        // 设置 GridBagConstraints 位置
        gbc.gridx = (count % cardsPerRow);
        gbc.gridy = count / cardsPerRow;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;

        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new BorderLayout());
        imagePanel.setPreferredSize(new Dimension(260, 180));
        imagePanel.setBackground(new Color(245, 245, 245));
        imagePanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        try {
            String imagePath = carousel.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                BufferedImage originalImage = ImageIO.read(new File(imagePath));
                if (originalImage != null) {
                    int targetWidth = 260;
                    int targetHeight = 180;
                    double scale = Math.min((double) targetWidth / originalImage.getWidth(),
                            (double) targetHeight / originalImage.getHeight());
                    if (scale > 1)
                        scale = 1;

                    int scaledWidth = (int) (originalImage.getWidth() * scale);
                    int scaledHeight = (int) (originalImage.getHeight() * scale);

                    Image scaledImage = originalImage.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
                    JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                    imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    imageLabel.setVerticalAlignment(SwingConstants.CENTER);
                    imagePanel.add(imageLabel, BorderLayout.CENTER);
                } else {
                    addPlaceholderImage(imagePanel, carousel.getName());
                }
            } else {
                addPlaceholderImage(imagePanel, carousel.getName());
            }
        } catch (Exception e) {
            addPlaceholderImage(imagePanel, carousel.getName());
        }

        card.add(imagePanel);

        JLabel nameLabel = new JLabel(carousel.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nameLabel.setForeground(new Color(30, 30, 30));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
        card.add(nameLabel);

        JLabel statusLabel = new JLabel(carousel.getStatus() == 1 ? "状态：展示中" : "状态：已隐藏");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusLabel.setForeground(carousel.getStatus() == 1 ? new Color(34, 197, 94) : new Color(239, 68, 68));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setBorder(new EmptyBorder(5, 0, 10, 0));
        card.add(statusLabel);

        JButton toggleButton = new JButton(carousel.getStatus() == 1 ? "不展示" : "展示");
        toggleButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        toggleButton.setPreferredSize(new Dimension(120, 35));
        toggleButton.setForeground(Color.WHITE);
        toggleButton.setBackground(carousel.getStatus() == 1 ? new Color(239, 68, 68) : new Color(34, 197, 94));
        toggleButton.setBorder(null);
        toggleButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        toggleButton.addActionListener(e -> toggleCarouselStatus(carousel.getId()));
        card.add(toggleButton);

        cardsPanel.add(card, gbc);
    }

    private void addPlaceholderImage(JPanel panel, String name) {
        JLabel placeholderLabel = new JLabel();
        placeholderLabel.setLayout(new BoxLayout(placeholderLabel, BoxLayout.Y_AXIS));
        placeholderLabel.setBackground(new Color(245, 245, 245));

        JLabel iconLabel = new JLabel("🖼");
        iconLabel.setFont(new Font("微软雅黑", Font.PLAIN, 48));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setBorder(new EmptyBorder(30, 0, 10, 0));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        nameLabel.setForeground(new Color(150, 150, 150));
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);

        placeholderLabel.add(iconLabel);
        placeholderLabel.add(nameLabel);
        panel.add(placeholderLabel, BorderLayout.CENTER);
    }

    private void addAddCard(GridBagConstraints gbc, int count, int cardsPerRow) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(280, 280));
        card.setMaximumSize(new Dimension(280, 280));
        card.setMinimumSize(new Dimension(280, 280));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createDashedBorder(new Color(200, 200, 200), 2, 5));

        JButton addButton = new JButton("+ 添加轮播图");
        addButton.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        addButton.setPreferredSize(new Dimension(180, 45));
        addButton.setBackground(new Color(34, 197, 94));
        addButton.setForeground(Color.WHITE);
        addButton.setBorder(null);
        addButton.addActionListener(e -> showAddDialog());

        card.add(addButton, BorderLayout.CENTER);

        // 设置 GridBagConstraints 位置
        gbc.gridx = (count % cardsPerRow);
        gbc.gridy = count / cardsPerRow;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;

        cardsPanel.add(card, gbc);
    }

    private void toggleCarouselStatus(int carouselId) {
        boolean success = carouselService.toggleStatus(carouselId);
        if (success) {
            loadCarousels();
            JOptionPane.showMessageDialog(this, "状态切换成功", "提示", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "状态切换失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddDialog() {
        // 创建文件选择器
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择轮播图图片");

        // 设置文件过滤器，只允许选择图片文件
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "图片文件 (*.jpg, *.jpeg, *.png, *.gif, *.bmp)",
                "jpg", "jpeg", "png", "gif", "bmp");
        fileChooser.setFileFilter(filter);
        fileChooser.setAcceptAllFileFilterUsed(false);

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            // 弹出输入框让用户输入轮播图名称
            String name = JOptionPane.showInputDialog(this, "请输入轮播图名称：", "轮播图名称", JOptionPane.PLAIN_MESSAGE);

            if (name == null || name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "轮播图名称不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 保存图片并添加到数据库
            if (saveCarouselImage(selectedFile, name.trim())) {
                loadCarousels();
                JOptionPane.showMessageDialog(this, "轮播图添加成功", "提示", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "轮播图添加失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 保存轮播图图片并添加到数据库
     */
    private boolean saveCarouselImage(File sourceFile, String name) {
        try {
            // 确保 img/ad 目录存在
            File targetDir = new File("img/ad");
            if (!targetDir.exists()) {
                targetDir.mkdirs();
            }

            // 读取原始图片
            BufferedImage originalImage = ImageIO.read(sourceFile);
            if (originalImage == null) {
                JOptionPane.showMessageDialog(this, "无法读取图片文件", "错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            // 生成唯一的文件名
            String fileName = UUID.randomUUID().toString().replace("-", "") + ".png";
            File targetFile = new File(targetDir, fileName);

            // 转换为PNG格式并保存
            BufferedImage pngImage = new BufferedImage(
                    originalImage.getWidth(),
                    originalImage.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = pngImage.createGraphics();
            g2d.drawImage(originalImage, 0, 0, null);
            g2d.dispose();

            // 保存为PNG
            ImageIO.write(pngImage, "PNG", targetFile);

            // 创建轮播图对象并保存到数据库
            Carousel carousel = new Carousel();
            carousel.setName(name);
            carousel.setImagePath("img/ad/" + fileName);
            carousel.setStatus(1); // 默认展示
            carousel.setDescription("");
            carousel.setSortOrder(0);

            int id = carouselService.addCarousel(carousel);
            return id > 0;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "保存图片失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}