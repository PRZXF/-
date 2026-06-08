package com.office.shopping.controller;

import com.office.shopping.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户统计图表面板
 * 用于显示用户增长的折线图
 */
public class UserChartPanel extends JPanel {
    private UserService userService = new UserService();
    private String currentType = "day";
    private List<String[]> chartData = new ArrayList<>();

    private static final Color TOTAL_COLOR = new Color(41, 128, 185);
    private static final Color SELLER_COLOR = new Color(39, 174, 96);
    private static final Color BUYER_COLOR = new Color(155, 89, 182);
    private static final Color GRID_COLOR = new Color(220, 220, 220);
    private static final Color AXIS_COLOR = new Color(100, 100, 100);

    private static final int PADDING_LEFT = 60;
    private static final int PADDING_RIGHT = 30;
    private static final int PADDING_TOP = 30;
    private static final int PADDING_BOTTOM = 50;
    private static final int POINT_RADIUS = 5;

    public UserChartPanel(String type) {
        this.currentType = type;
        loadData();
        setPreferredSize(new Dimension(calculateWidth(), 450));
        setBackground(Color.WHITE);
    }

    private int calculateWidth() {
        int dataPoints = chartData.size();
        if (dataPoints <= 1)
            return 600;
        return Math.max(600, dataPoints * 100);
    }

    public void updateChart(String type) {
        this.currentType = type;
        loadData();
        setPreferredSize(new Dimension(calculateWidth(), 450));
        revalidate();
        repaint();
    }

    private void loadData() {
        chartData = userService.getUserStatsByDate(currentType);
        if (chartData == null) {
            chartData = new ArrayList<>();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // 计算图表区域
        int chartLeft = PADDING_LEFT;
        int chartRight = width - PADDING_RIGHT;
        int chartTop = PADDING_TOP;
        int chartBottom = height - PADDING_BOTTOM;
        int chartWidth = chartRight - chartLeft;
        int chartHeight = chartBottom - chartTop;

        if (chartData.isEmpty()) {
            g2d.setColor(new Color(150, 150, 150));
            g2d.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            g2d.drawString("暂无数据", width / 2 - 30, height / 2);
            return;
        }

        // 计算最大值
        int maxValue = 1;
        for (String[] row : chartData) {
            int total = Integer.parseInt(row[1]);
            if (total > maxValue)
                maxValue = total;
        }
        maxValue = (int) Math.ceil(maxValue * 1.2);
        if (maxValue < 10)
            maxValue = 10;

        // 绘制网格线
        g2d.setColor(GRID_COLOR);
        int gridLines = 5;
        for (int i = 0; i <= gridLines; i++) {
            int y = chartTop + (chartHeight * i) / gridLines;
            g2d.drawLine(chartLeft, y, chartRight, y);
        }

        // 绘制Y轴标签
        g2d.setColor(AXIS_COLOR);
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        for (int i = 0; i <= gridLines; i++) {
            int y = chartTop + (chartHeight * i) / gridLines;
            int value = maxValue - (maxValue * i) / gridLines;
            String label = String.valueOf(value);
            g2d.drawString(label, chartLeft - 35, y + 4);
        }

        // 绘制X轴标签
        int dataCount = chartData.size();
        int labelStep = Math.max(1, dataCount / 10);
        for (int i = 0; i < dataCount; i += labelStep) {
            String[] row = chartData.get(i);
            int x = chartLeft + (chartWidth * i) / Math.max(1, dataCount - 1);
            String label = row[0];
            if (label.length() > 10) {
                label = label.substring(0, 4) + "...";
            }
            g2d.drawString(label, x - 20, chartBottom + 20);
        }

        // 计算X坐标
        int[] xPoints = new int[dataCount];
        for (int i = 0; i < dataCount; i++) {
            if (dataCount == 1) {
                xPoints[i] = chartLeft + chartWidth / 2;
            } else {
                xPoints[i] = chartLeft + (chartWidth * i) / (dataCount - 1);
            }
        }

        // 计算Y坐标
        int[] totalY = new int[dataCount];
        int[] sellerY = new int[dataCount];
        int[] buyerY = new int[dataCount];

        for (int i = 0; i < dataCount; i++) {
            int total = Integer.parseInt(chartData.get(i)[1]);
            int sellers = Integer.parseInt(chartData.get(i)[2]);
            int buyers = Integer.parseInt(chartData.get(i)[3]);

            totalY[i] = chartBottom - (int) ((total * chartHeight) / maxValue);
            sellerY[i] = chartBottom - (int) ((sellers * chartHeight) / maxValue);
            buyerY[i] = chartBottom - (int) ((buyers * chartHeight) / maxValue);
        }

        // 绘制总用户数折线
        drawLine(g2d, xPoints, totalY, TOTAL_COLOR);
        drawPoints(g2d, xPoints, totalY, TOTAL_COLOR);

        // 绘制商家数量折线
        drawLine(g2d, xPoints, sellerY, SELLER_COLOR);
        drawPoints(g2d, xPoints, sellerY, SELLER_COLOR);

        // 绘制买家数量折线
        drawLine(g2d, xPoints, buyerY, BUYER_COLOR);
        drawPoints(g2d, xPoints, buyerY, BUYER_COLOR);
    }

    private void drawLine(Graphics2D g2d, int[] xPoints, int[] yPoints, Color color) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2.5f));

        for (int i = 0; i < xPoints.length - 1; i++) {
            g2d.drawLine(xPoints[i], yPoints[i], xPoints[i + 1], yPoints[i + 1]);
        }
    }

    private void drawPoints(Graphics2D g2d, int[] xPoints, int[] yPoints, Color color) {
        g2d.setColor(color);
        for (int i = 0; i < xPoints.length; i++) {
            g2d.fillOval(xPoints[i] - POINT_RADIUS / 2, yPoints[i] - POINT_RADIUS / 2, POINT_RADIUS, POINT_RADIUS);
        }
    }
}
