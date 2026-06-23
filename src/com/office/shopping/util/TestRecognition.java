package com.office.shopping.util;

/**
 * 测试AI识别功能
 */
public class TestRecognition {
    public static void main(String[] args) {
        System.out.println("=== 测试AI图像识别 ===");

        // 测试图片路径
        String imagePath = "C:\\Users\\素华\\Desktop\\6fed597d8b46e288e80009e32cdbae06.png";

        System.out.println("图片路径: " + imagePath);
        System.out.println("开始识别...");

        // 调用识别
        AIRecognitionClient.RecognitionResponse response = AIRecognitionClient.recognizeImage(imagePath);

        System.out.println("\n识别结果:");
        if (response.isSuccess()) {
            System.out.println("成功: 是");
            System.out.println("识别到 " + response.getPredictions().size() + " 个物品");

            for (AIRecognitionClient.RecognitionResult result : response.getPredictions()) {
                System.out.println("  - " + result.getLabel() + " (" + result.getCategory() + "): "
                        + String.format("%.2f%%", result.getConfidence() * 100));
            }

            if (response.getBestMatch() != null) {
                System.out.println("最佳匹配: " + response.getBestMatch().getLabel());
            }

            System.out.println("商品关键词: " + response.getProductKeywords());
        } else {
            System.out.println("成功: 否");
            System.out.println("错误信息: " + response.getError());
        }
    }
}