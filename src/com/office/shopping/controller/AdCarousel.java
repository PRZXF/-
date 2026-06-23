package com.office.shopping.controller;

import com.office.shopping.model.Carousel;
import com.office.shopping.service.CarouselService;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AdCarousel extends JDialog {
    private List<ImageIcon> images;
    private JLabel imageLabel;
    private int currentIndex = 0;
    private Timer timer;

    public AdCarousel(JFrame parent) {
        super(parent, "Advertisement Carousel", true);
        setSize(800, 600);
        setResizable(false);
        setLocationRelativeTo(parent);

        loadImagesFromDB();

        imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        add(imageLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        startCarousel();
    }

    private void loadImagesFromDB() {
        images = new ArrayList<>();
        CarouselService carouselService = new CarouselService();

        try {
            List<Carousel> activeCarousels = carouselService.getActiveCarousels();

            if (activeCarousels != null && !activeCarousels.isEmpty()) {
                System.out.println("=== Loading carousels from database ===");
                for (Carousel carousel : activeCarousels) {
                    String imagePath = carousel.getImagePath();
                    if (imagePath != null && !imagePath.isEmpty()) {
                        File imageFile = new File(imagePath);
                        if (imageFile.exists()) {
                            System.out.println("Carousel: " + carousel.getName() + " - " + imagePath);
                            try {
                                ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
                                Image image = icon.getImage();
                                if (image != null) {
                                    Image scaledImage = image.getScaledInstance(800, 600, Image.SCALE_SMOOTH);
                                    images.add(new ImageIcon(scaledImage));
                                }
                            } catch (Exception e) {
                                System.out.println("Failed to load image: " + imagePath);
                            }
                        } else {
                            System.out.println("Image file not found: " + imagePath);
                        }
                    }
                }
                System.out.println("=== Database carousel loading completed ===");
            }
        } catch (Exception e) {
            System.out.println("Failed to load carousels from database, trying local directory");
            e.printStackTrace();
        }

        if (images.isEmpty()) {
            loadImagesFromLocal();
        }
    }

    private void loadImagesFromLocal() {
        System.out.println("=== Loading carousels from local directory ===");

        File adDir = new File("img/ad");
        if (!adDir.exists()) {
            adDir.mkdirs();
        }

        File[] imageFiles = adDir.listFiles((dir, name) -> {
            name = name.toLowerCase();
            return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".gif")
                    || name.endsWith(".webp");
        });

        if (imageFiles != null && imageFiles.length > 0) {
            for (File file : imageFiles) {
                System.out.println("Image name: " + file.getName());
                try {
                    ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                    Image image = icon.getImage();
                    if (image != null) {
                        Image scaledImage = image.getScaledInstance(800, 600, Image.SCALE_SMOOTH);
                        images.add(new ImageIcon(scaledImage));
                    }
                } catch (Exception e) {
                    System.out.println("Failed to load image: " + file.getName() + ", using default image");
                    addDefaultImage();
                }
            }
        } else {
            System.out.println("No advertisement images found, using default image");
            addDefaultImage();
        }
        System.out.println("=== Local image loading completed ===");
    }

    private void addDefaultImage() {
        try {
            ImageIcon defaultIcon = new ImageIcon("img/userimg/haven't_photo.png");
            Image image = defaultIcon.getImage();
            Image scaledImage = image.getScaledInstance(800, 600, Image.SCALE_SMOOTH);
            images.add(new ImageIcon(scaledImage));
        } catch (Exception e) {
            BufferedImage blankImage = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = blankImage.createGraphics();
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.fillRect(0, 0, 800, 600);
            g2d.setColor(Color.DARK_GRAY);
            g2d.setFont(new Font("Arial", Font.PLAIN, 24));
            g2d.drawString("No advertisement images", 280, 300);
            g2d.dispose();
            images.add(new ImageIcon(blankImage));
        }
    }

    private void startCarousel() {
        if (images.isEmpty())
            return;

        imageLabel.setIcon(images.get(0));

        timer = new Timer(3000, e -> {
            currentIndex = (currentIndex + 1) % images.size();
            imageLabel.setIcon(images.get(currentIndex));
        });
        timer.start();
    }

    @Override
    public void dispose() {
        if (timer != null) {
            timer.stop();
        }
        super.dispose();
    }
}