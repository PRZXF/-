package com.office.shopping.controller;

import com.office.shopping.dao.OrderDAO;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 账单统计图表面板
 * 用于显示收入和支出的折线图
 */
public class BillChartPanel extends JPanel {
    private OrderDAO orderDAO = new OrderDAO();
    private String currentType = "day";
    private int sellerId = 0; // 商家ID，0表示不限
    private List<String[]> chartData = new ArrayList<>();

    private static final Color ACTUAL_PAY_COLOR = new Color(230, 126, 34); // 实付金额-橙色
    private static final Color ORIGINAL_PRICE_COLOR = new Color(52, 152, 219); // 原价-蓝色
    private static final Color PROFIT_COLOR = new Color(46, 204, 113); // 抽成利润-绿色
    private static final Color GRID_COLOR = new Color(220, 220, 220);
    private static final Color AXIS_COLOR = new Color(100, 100, 100);

    private static final int PADDING_LEFT = 60;
    private static final int PADDING_RIGHT = 30;
    private static final int PADDING_TOP = 30;
    private static final int PADDING_BOTTOM = 50;
    private static final int POINT_RADIUS = 5;

    public BillChartPanel(String type) {
        this(type, 0);
    }

    public BillChartPanel(String type, int sellerId) {
        this.currentType = type;
        this.sellerId = sellerId;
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
        try {
            chartData = orderDAO.getBillStatsByDate(currentType, sellerId);
            if (chartData == null) {
                chartData = new ArrayList<>();
            }
            System.out.println("=== 账单数据加载 ===");
            System.out.println("类型: " + currentType);
            System.out.println("商家ID: " + (sellerId > 0 ? sellerId : "全部"));
            System.out.println("数据条数: " + chartData.size());
            for (String[] row : chartData) {
                System.out.println("日期: " + row[0] + ", 实付: " + row[1] + ", 原价: " + row[2] + ", 利润: " + row[3]);
            }
        } catch (Exception e) {
            System.err.println("账单数据加载失败: " + e.getMessage());
            e.printStackTrace();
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
        double maxValue = 1;
        for (String[] row : chartData) {
            double actualPay = Double.parseDouble(row[1]);
            double originalPrice = Double.parseDouble(row[2]);
            double profit = Double.parseDouble(row[3]);
            if (actualPay > maxValue)
                maxValue = actualPay;
            if (originalPrice > maxValue)
                maxValue = originalPrice;
            if (profit > maxValue)
                maxValue = profit;
        }
        maxValue = Math.ceil(maxValue * 1.2);
        if (maxValue < 100)
            maxValue = 100;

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
            double value = maxValue - (maxValue * i) / gridLines;
            String label = value >= 1000 ? String.format("%.0fk", value / 1000) : String.format("%.0f", value);
            g2d.drawString(label, chartLeft - 40, y + 4);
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
        int[] actualPayY = new int[dataCount];
        int[] originalPriceY = new int[dataCount];
        int[] profitY = new int[dataCount];

        for (int i = 0; i < dataCount; i++) {
            double actualPay = Double.parseDouble(chartData.get(i)[1]);
            double originalPrice = Double.parseDouble(chartData.get(i)[2]);
            double profit = Double.parseDouble(chartData.get(i)[3]);

            actualPayY[i] = chartBottom - (int) ((actualPay * chartHeight) / maxValue);
            originalPriceY[i] = chartBottom - (int) ((originalPrice * chartHeight) / maxValue);
            profitY[i] = chartBottom - (int) ((profit * chartHeight) / maxValue);
        }

        // 绘制实付金额折线
        drawLine(g2d, xPoints, actualPayY, ACTUAL_PAY_COLOR);
        drawPoints(g2d, xPoints, actualPayY, ACTUAL_PAY_COLOR);

        // 绘制原价折线
        drawLine(g2d, xPoints, originalPriceY, ORIGINAL_PRICE_COLOR);
        drawPoints(g2d, xPoints, originalPriceY, ORIGINAL_PRICE_COLOR);

        // 绘制抽成利润折线
        drawLine(g2d, xPoints, profitY, PROFIT_COLOR);
        drawPoints(g2d, xPoints, profitY, PROFIT_COLOR);

        // 绘制图例
        drawLegend(g2d, width, height);
    }

    private void drawLegend(Graphics2D g2d, int width, int height) {
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        int legendX = width - 180;
        int legendY = 20;
        int lineLength = 20;
        int gap = 45;

        // 实付金额
        g2d.setColor(ACTUAL_PAY_COLOR);
        g2d.drawLine(legendX, legendY + 5, legendX + lineLength, legendY + 5);
        g2d.setColor(Color.BLACK);
        g2d.drawString("实付金额", legendX + lineLength + 5, legendY + 10);

        // 原价
        g2d.setColor(ORIGINAL_PRICE_COLOR);
        g2d.drawLine(legendX + gap, legendY + 5, legendX + gap + lineLength, legendY + 5);
        g2d.setColor(Color.BLACK);
        g2d.drawString("原价", legendX + gap + lineLength + 5, legendY + 10);

        // 抽成利润
        g2d.setColor(PROFIT_COLOR);
        g2d.drawLine(legendX + gap * 2, legendY + 5, legendX + gap * 2 + lineLength, legendY + 5);
        g2d.setColor(Color.BLACK);
        g2d.drawString("抽成利润", legendX + gap * 2 + lineLength + 5, legendY + 10);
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
