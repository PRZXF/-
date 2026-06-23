package com.office.shopping.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI图像识别客户端
 * 调用Python脚本进行图像识别，返回识别结果
 */
public class AIRecognitionClient {

    /**
     * 识别结果类
     */
    public static class RecognitionResult {
        private int rank;
        private String label;
        private String chineseLabel; // 中文翻译
        private double confidence;
        private String category;

        public RecognitionResult(int rank, String label, String chineseLabel, double confidence, String category) {
            this.rank = rank;
            this.label = label;
            this.chineseLabel = chineseLabel;
            this.confidence = confidence;
            this.category = category;
        }

        public int getRank() {
            return rank;
        }

        public String getLabel() {
            return label;
        }

        public String getChineseLabel() {
            return chineseLabel;
        }

        public double getConfidence() {
            return confidence;
        }

        public String getCategory() {
            return category;
        }

        @Override
        public String toString() {
            String displayLabel = (chineseLabel != null && !chineseLabel.isEmpty()) ? chineseLabel : label;
            return String.format("%d. %s (%.2f%%)", rank, displayLabel, confidence * 100);
        }
    }

    /**
     * 识别响应类
     */
    public static class RecognitionResponse {
        private boolean success;
        private List<RecognitionResult> predictions;
        private RecognitionResult bestMatch;
        private List<String> productKeywords; // 商品关键词，用于搜索商品
        private String error;

        public RecognitionResponse(boolean success, List<RecognitionResult> predictions,
                RecognitionResult bestMatch, List<String> productKeywords, String error) {
            this.success = success;
            this.predictions = predictions;
            this.bestMatch = bestMatch;
            this.productKeywords = productKeywords;
            this.error = error;
        }

        public boolean isSuccess() {
            return success;
        }

        public List<RecognitionResult> getPredictions() {
            return predictions;
        }

        public RecognitionResult getBestMatch() {
            return bestMatch;
        }

        public List<String> getProductKeywords() {
            return productKeywords;
        }

        public String getError() {
            return error;
        }
    }

    /**
     * 查找Python命令
     * 
     * @return Python命令路径，失败返回null
     */
    public static String findPythonCommand() {
        String[] commands = { "python", "python3", "py" };

        for (String cmd : commands) {
            try {
                ProcessBuilder pb = new ProcessBuilder(cmd, "--version");
                pb.redirectErrorStream(true);
                Process process = pb.start();

                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line = reader.readLine();
                reader.close();

                int exitCode = process.waitFor();
                if (exitCode == 0 && line != null && line.contains("Python")) {
                    System.out.println("找到Python: " + cmd);
                    return cmd;
                }
            } catch (Exception e) {
                // 继续尝试下一个
            }
        }

        return null;
    }

    /**
     * 获取Python脚本路径
     * 
     * @return Python脚本的绝对路径
     */
    private static String findScriptPath() {
        String currentDir = System.getProperty("user.dir");
        String scriptPath = currentDir + File.separator + "ai_service" + File.separator + "image_recognition.py";

        File scriptFile = new File(scriptPath);
        if (!scriptFile.exists()) {
            scriptPath = "ai_service" + File.separator + "image_recognition.py";
            scriptFile = new File(scriptPath);
            if (!scriptFile.exists()) {
                scriptPath = new File(currentDir).getParent() + File.separator + "ai_service" + File.separator
                        + "image_recognition.py";
                scriptFile = new File(scriptPath);
            }
        }

        if (!scriptFile.exists()) {
            System.err.println("AI识别脚本未找到: " + scriptPath);
            return null;
        }

        return scriptFile.getAbsolutePath();
    }

    /**
     * 识别图片文件
     * 调用Python脚本进行图像识别
     * 
     * @param imagePath 图片文件路径
     * @return 识别响应
     */
    public static RecognitionResponse recognizeImage(String imagePath) {
        try {
            File imageFile = new File(imagePath);
            if (!imageFile.exists()) {
                return new RecognitionResponse(false, null, null, null, "图片文件不存在: " + imagePath);
            }

            // 查找Python命令
            String pythonCmd = findPythonCommand();
            if (pythonCmd == null) {
                return new RecognitionResponse(false, null, null, null, "未找到Python命令，请安装Python并添加到PATH");
            }

            // 查找脚本路径
            String scriptPath = findScriptPath();
            if (scriptPath == null) {
                return new RecognitionResponse(false, null, null, null, "未找到AI识别脚本 image_recognition.py");
            }

            System.out.println("正在识别图片: " + imageFile.getName());

            // 调用Python脚本，使用--json参数获取JSON输出
            ProcessBuilder pb = new ProcessBuilder(pythonCmd, scriptPath, imageFile.getAbsolutePath(), "--json");
            pb.redirectErrorStream(true);

            // 设置工作目录
            File scriptDir = new File(scriptPath).getParentFile();
            if (scriptDir != null) {
                pb.directory(scriptDir);
            }

            Process process = pb.start();

            // 读取脚本输出
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder outputBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                outputBuilder.append(line);
            }
            reader.close();

            // 等待进程结束
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                return new RecognitionResponse(false, null, null, null, "Python脚本执行失败，退出码: " + exitCode);
            }

            // 解析JSON响应
            String jsonResponse = outputBuilder.toString();
            System.out.println("识别完成，结果: " + jsonResponse);

            return parseRecognitionResponse(jsonResponse);

        } catch (Exception e) {
            e.printStackTrace();
            return new RecognitionResponse(false, null, null, null, "识别失败: " + e.getMessage());
        }
    }

    /**
     * 解析JSON识别响应
     * 使用正则表达式提取关键信息
     */
    private static RecognitionResponse parseRecognitionResponse(String jsonResponse) {
        try {
            // 打印原始响应用于调试
            System.out.println("原始JSON响应: " + jsonResponse);

            // 检查success字段（支持带空格和不带空格的格式）
            Pattern successPattern = Pattern.compile("\"success\"\\s*:\\s*(true|false)");
            Matcher successMatcher = successPattern.matcher(jsonResponse);

            boolean success = false;
            if (successMatcher.find()) {
                success = Boolean.parseBoolean(successMatcher.group(1));
            }

            if (!success) {
                String error = extractStringValue(jsonResponse, "error");
                return new RecognitionResponse(false, null, null, null, error != null ? error : "未知错误");
            }

            // 解析识别结果
            List<RecognitionResult> predictions = new ArrayList<>();

            // 提取detections数组（处理嵌套JSON）
            int detectionsStart = jsonResponse.indexOf("\"detections\":");
            if (detectionsStart != -1) {
                int arrayStart = jsonResponse.indexOf('[', detectionsStart);
                int arrayEnd = findMatchingBracket(jsonResponse, arrayStart);

                if (arrayStart != -1 && arrayEnd != -1) {
                    String detectionsArray = jsonResponse.substring(arrayStart, arrayEnd + 1);

                    // 使用更健壮的方式提取每个对象
                    int depth = 0;
                    int rank = 1;
                    StringBuilder currentObject = new StringBuilder();

                    for (char c : detectionsArray.toCharArray()) {
                        if (c == '{') {
                            depth++;
                            currentObject.append(c);
                        } else if (c == '}') {
                            depth--;
                            currentObject.append(c);
                            if (depth == 0 && currentObject.length() > 2) {
                                String itemStr = currentObject.toString();

                                String label = extractStringValue(itemStr, "label");
                                String confidenceStr = extractNumberValue(itemStr, "confidence");

                                if (label != null && confidenceStr != null) {
                                    try {
                                        double confidence = Double.parseDouble(confidenceStr);
                                        String category = extractCategory(label);
                                        // 使用中文翻译（如果没有则使用原标签）
                                        String chineseLabel = translateLabel(label);
                                        predictions.add(new RecognitionResult(rank++, label, chineseLabel, confidence,
                                                category));
                                    } catch (NumberFormatException e) {
                                        System.err.println("解析置信度失败: " + confidenceStr);
                                    }
                                }
                                currentObject = new StringBuilder();
                            }
                        } else if (depth > 0) {
                            currentObject.append(c);
                        }
                    }
                }
            }

            // 如果detections为空，尝试从labels字段提取
            if (predictions.isEmpty()) {
                Pattern labelsPattern = Pattern.compile("\"labels\"\\s*:\\s*\\[([^\\]]*)\\]");
                Matcher labelsMatcher = labelsPattern.matcher(jsonResponse);

                if (labelsMatcher.find()) {
                    String labelsStr = labelsMatcher.group(1);
                    Pattern labelPattern = Pattern.compile("\"([^\"]+)\"");
                    Matcher labelMatcher = labelPattern.matcher(labelsStr);

                    int rank = 1;
                    while (labelMatcher.find()) {
                        String label = labelMatcher.group(1);
                        // 默认置信度设为0.8（因为没有具体值）
                        String category = extractCategory(label);
                        String chineseLabel = translateLabel(label);
                        predictions.add(new RecognitionResult(rank++, label, chineseLabel, 0.8, category));
                    }
                }
            }

            // 提取商品关键词
            List<String> productKeywords = new ArrayList<>();
            Pattern keywordsPattern = Pattern.compile("\"product_keywords\"\\s*:\\s*\\[([^\\]]*)\\]");
            Matcher keywordsMatcher = keywordsPattern.matcher(jsonResponse);

            if (keywordsMatcher.find()) {
                String keywordsStr = keywordsMatcher.group(1);
                Pattern keywordPattern = Pattern.compile("\"([^\"]+)\"");
                Matcher keywordMatcher = keywordPattern.matcher(keywordsStr);

                while (keywordMatcher.find()) {
                    productKeywords.add(keywordMatcher.group(1));
                }
            }

            // 如果商品关键词为空，尝试使用best_match作为关键词
            if (productKeywords.isEmpty()) {
                String bestMatchLabel = extractStringValue(jsonResponse, "best_match");
                if (bestMatchLabel != null && !bestMatchLabel.isEmpty()) {
                    productKeywords.add(bestMatchLabel);
                }
            }

            // 获取最佳匹配（置信度最高的结果）
            RecognitionResult bestMatch = null;
            double maxConfidence = 0;
            for (RecognitionResult result : predictions) {
                if (result.getConfidence() > maxConfidence) {
                    maxConfidence = result.getConfidence();
                    bestMatch = result;
                }
            }

            // 如果还是没有最佳匹配，尝试直接从best_match字段获取
            if (bestMatch == null) {
                String bestMatchLabel = extractStringValue(jsonResponse, "best_match");
                if (bestMatchLabel != null && !bestMatchLabel.isEmpty()) {
                    String category = extractCategory(bestMatchLabel);
                    String chineseLabel = translateLabel(bestMatchLabel);
                    bestMatch = new RecognitionResult(1, bestMatchLabel, chineseLabel, 0.8, category);
                    predictions.add(bestMatch);
                }
            }

            return new RecognitionResponse(true, predictions, bestMatch, productKeywords, null);

        } catch (Exception e) {
            e.printStackTrace();
            return new RecognitionResponse(false, null, null, null, "解析响应失败: " + e.getMessage());
        }
    }

    /**
     * 提取字符串值
     */
    private static String extractStringValue(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 提取数字值
     */
    private static String extractNumberValue(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*([0-9.]+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 查找匹配的括号位置（处理嵌套）
     */
    private static int findMatchingBracket(String str, int startIndex) {
        if (startIndex < 0 || startIndex >= str.length()) {
            return -1;
        }

        char opening = str.charAt(startIndex);
        char closing = opening == '[' ? ']' : (opening == '{' ? '}' : '\0');

        if (closing == '\0') {
            return -1;
        }

        int depth = 1;
        for (int i = startIndex + 1; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == opening) {
                depth++;
            } else if (c == closing) {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }

        return -1;
    }

    /**
     * 英文标签翻译为中文
     */
    private static String translateLabel(String label) {
        if (label == null || label.isEmpty()) {
            return label;
        }

        String labelLower = label.toLowerCase().trim();

        // 翻译字典
        java.util.Map<String, String> translations = new java.util.HashMap<>();

        // 电子设备
        translations.put("laptop", "笔记本电脑");
        translations.put("notebook", "笔记本电脑");
        translations.put("computer", "电脑");
        translations.put("phone", "手机");
        translations.put("mobile", "手机");
        translations.put("cell phone", "手机");
        translations.put("cellular", "手机");
        translations.put("tablet", "平板电脑");
        translations.put("ipad", "iPad");
        translations.put("keyboard", "键盘");
        translations.put("mouse", "鼠标");
        translations.put("monitor", "显示器");
        translations.put("screen", "屏幕");
        translations.put("display", "显示屏");
        translations.put("headphones", "耳机");
        translations.put("earphones", "耳机");
        translations.put("headset", "耳麦");
        translations.put("speaker", "音响");
        translations.put("camera", "相机");
        translations.put("webcam", "摄像头");
        translations.put("television", "电视");
        translations.put("tv", "电视");
        translations.put("smartphone", "智能手机");
        translations.put("smart watch", "智能手表");
        translations.put("watch", "手表");
        translations.put("clock", "时钟");

        // 服装
        translations.put("shirt", "衬衫");
        translations.put("t-shirt", "T恤");
        translations.put("coat", "外套");
        translations.put("jacket", "夹克");
        translations.put("dress", "连衣裙");
        translations.put("pants", "裤子");
        translations.put("jeans", "牛仔裤");
        translations.put("trousers", "长裤");
        translations.put("shorts", "短裤");
        translations.put("shoes", "鞋子");
        translations.put("sneakers", "运动鞋");
        translations.put("boots", "靴子");
        translations.put("sandals", "凉鞋");
        translations.put("socks", "袜子");
        translations.put("hat", "帽子");
        translations.put("cap", "帽子");
        translations.put("glasses", "眼镜");
        translations.put("sunglasses", "太阳镜");
        translations.put("tie", "领带");
        translations.put("scarf", "围巾");
        translations.put("bag", "包");
        translations.put("backpack", "背包");
        translations.put("handbag", "手提包");
        translations.put("purse", "钱包");
        translations.put("wallet", "钱包");

        // 食物
        translations.put("food", "食物");
        translations.put("apple", "苹果");
        translations.put("banana", "香蕉");
        translations.put("orange", "橙子");
        translations.put("grape", "葡萄");
        translations.put("watermelon", "西瓜");
        translations.put("pizza", "披萨");
        translations.put("cake", "蛋糕");
        translations.put("bread", "面包");
        translations.put("rice", "米饭");
        translations.put("noodles", "面条");
        translations.put("hamburger", "汉堡");
        translations.put("hot dog", "热狗");
        translations.put("ice cream", "冰淇淋");
        translations.put("coffee", "咖啡");
        translations.put("tea", "茶");
        translations.put("drink", "饮料");
        translations.put("bottle", "瓶子");
        translations.put("cup", "杯子");
        translations.put("bowl", "碗");
        translations.put("plate", "盘子");

        // 家具
        translations.put("chair", "椅子");
        translations.put("table", "桌子");
        translations.put("desk", "书桌");
        translations.put("bed", "床");
        translations.put("sofa", "沙发");
        translations.put("couch", "沙发");
        translations.put("bench", "长椅");
        translations.put("bookshelf", "书架");
        translations.put("cabinet", "柜子");
        translations.put("wardrobe", "衣柜");
        translations.put("dresser", "梳妆台");

        // 玩具和运动
        translations.put("toy", "玩具");
        translations.put("ball", "球");
        translations.put("basketball", "篮球");
        translations.put("football", "足球");
        translations.put("soccer", "足球");
        translations.put("baseball", "棒球");
        translations.put("tennis", "网球");
        translations.put("racket", "球拍");
        translations.put("bat", "球棒");
        translations.put("doll", "玩偶");
        translations.put("teddy bear", "泰迪熊");
        translations.put("car", "汽车");
        translations.put("truck", "卡车");
        translations.put("bike", "自行车");
        translations.put("bicycle", "自行车");
        translations.put("skateboard", "滑板");

        // 美妆
        translations.put("makeup", "化妆品");
        translations.put("lipstick", "口红");
        translations.put("perfume", "香水");
        translations.put("cosmetics", "化妆品");
        translations.put("brush", "刷子");
        translations.put("mirror", "镜子");

        // 珠宝
        translations.put("jewelry", "珠宝");
        translations.put("necklace", "项链");
        translations.put("ring", "戒指");
        translations.put("earring", "耳环");
        translations.put("bracelet", "手链");

        // 宠物
        translations.put("dog", "狗");
        translations.put("cat", "猫");
        translations.put("pet", "宠物");
        translations.put("fish", "鱼");
        translations.put("bird", "鸟");

        // 植物
        translations.put("plant", "植物");
        translations.put("flower", "花");
        translations.put("tree", "树");
        translations.put("potted plant", "盆栽");

        // 厨房用品
        translations.put("pot", "锅");
        translations.put("pan", "平底锅");
        translations.put("kettle", "水壶");
        translations.put("knife", "刀");
        translations.put("spoon", "勺子");
        translations.put("fork", "叉子");

        // 其他
        translations.put("book", "书");
        translations.put("bookcase", "书架");
        translations.put("newspaper", "报纸");
        translations.put("magazine", "杂志");
        translations.put("pen", "笔");
        translations.put("pencil", "铅笔");
        translations.put("paper", "纸");
        translations.put("box", "盒子");
        translations.put("umbrella", "雨伞");
        translations.put("suitcase", "行李箱");
        translations.put("luggage", "行李");
        translations.put("pillow", "枕头");
        translations.put("blanket", "毯子");
        translations.put("towel", "毛巾");
        translations.put("window", "窗户");
        translations.put("door", "门");
        translations.put("lamp", "灯");
        translations.put("light", "灯");
        translations.put("fan", "风扇");
        translations.put("air conditioner", "空调");
        translations.put("refrigerator", "冰箱");
        translations.put("oven", "烤箱");
        translations.put("microwave", "微波炉");
        translations.put("toaster", "烤面包机");
        translations.put("hair dryer", "吹风机");
        translations.put("washing machine", "洗衣机");
        translations.put("dryer", "烘干机");

        // 尝试精确匹配
        if (translations.containsKey(labelLower)) {
            return translations.get(labelLower);
        }

        // 尝试单词匹配
        String[] words = labelLower.split(" ");
        StringBuilder result = new StringBuilder();
        boolean translated = false;

        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                result.append(" ");
            }
            if (translations.containsKey(words[i])) {
                result.append(translations.get(words[i]));
                translated = true;
            } else {
                result.append(words[i]);
            }
        }

        if (translated) {
            return result.toString();
        }

        // 没有找到翻译，返回原标签
        return label;
    }

    /**
     * 从标签中提取类别
     */
    private static String extractCategory(String label) {
        String labelLower = label.toLowerCase();

        if (labelLower.contains("laptop") || labelLower.contains("notebook") || labelLower.contains("computer")) {
            return "电脑";
        } else if (labelLower.contains("phone") || labelLower.contains("cellular") || labelLower.contains("mobile")) {
            return "手机";
        } else if (labelLower.contains("tablet") || labelLower.contains("ipad")) {
            return "平板";
        } else if (labelLower.contains("keyboard")) {
            return "键盘";
        } else if (labelLower.contains("mouse")) {
            return "鼠标";
        } else if (labelLower.contains("monitor") || labelLower.contains("screen") || labelLower.contains("display")) {
            return "显示器";
        } else if (labelLower.contains("headphones") || labelLower.contains("earphones")
                || labelLower.contains("headset")) {
            return "耳机";
        } else if (labelLower.contains("shirt") || labelLower.contains("coat") || labelLower.contains("jacket")
                || labelLower.contains("dress")) {
            return "服装";
        } else if (labelLower.contains("shoe") || labelLower.contains("boot") || labelLower.contains("sneaker")) {
            return "鞋子";
        } else if (labelLower.contains("bag") || labelLower.contains("backpack") || labelLower.contains("handbag")) {
            return "箱包";
        } else if (labelLower.contains("watch")) {
            return "手表";
        } else if (labelLower.contains("glasses") || labelLower.contains("sunglasses")) {
            return "眼镜";
        } else if (labelLower.contains("apple") || labelLower.contains("banana") || labelLower.contains("pizza")
                || labelLower.contains("food")) {
            return "食品";
        } else if (labelLower.contains("book")) {
            return "图书";
        } else if (labelLower.contains("television") || labelLower.contains("tv") || labelLower.contains("camera")) {
            return "电子产品";
        } else if (labelLower.contains("desk") || labelLower.contains("chair") || labelLower.contains("table")
                || labelLower.contains("bed")) {
            return "家具";
        } else if (labelLower.contains("lipstick") || labelLower.contains("makeup") || labelLower.contains("perfume")) {
            return "美妆";
        } else if (labelLower.contains("toy") || labelLower.contains("doll") || labelLower.contains("teddy")) {
            return "玩具";
        } else if (labelLower.contains("necklace") || labelLower.contains("ring") || labelLower.contains("jewelry")) {
            return "珠宝首饰";
        } else if (labelLower.contains("dog") || labelLower.contains("cat") || labelLower.contains("pet")) {
            return "宠物";
        } else if (labelLower.contains("flower") || labelLower.contains("plant") || labelLower.contains("potted")) {
            return "绿植";
        } else if (labelLower.contains("basketball") || labelLower.contains("football")
                || labelLower.contains("sports")) {
            return "运动";
        } else if (labelLower.contains("kettle") || labelLower.contains("pot") || labelLower.contains("pan")) {
            return "厨具";
        }

        return "其他";
    }

    /**
     * 获取支持的分类列表
     */
    public static List<String> getSupportedCategories() {
        List<String> categories = new ArrayList<>();
        categories.add("电脑");
        categories.add("手机");
        categories.add("平板");
        categories.add("键盘");
        categories.add("鼠标");
        categories.add("显示器");
        categories.add("耳机");
        categories.add("服装");
        categories.add("鞋子");
        categories.add("箱包");
        categories.add("手表");
        categories.add("眼镜");
        categories.add("食品");
        categories.add("图书");
        categories.add("电子产品");
        categories.add("家具");
        categories.add("美妆");
        categories.add("玩具");
        categories.add("珠宝首饰");
        categories.add("宠物");
        categories.add("绿植");
        categories.add("运动");
        categories.add("厨具");
        categories.add("其他");
        return categories;
    }

    /**
     * 测试AI识别功能
     */
    public static void main(String[] args) {
        System.out.println("=== AI图像识别测试 ===");
        System.out.println();

        // 查找Python
        System.out.println("查找Python...");
        String pythonCmd = findPythonCommand();
        if (pythonCmd == null) {
            System.out.println("✗ 未找到Python命令");
            System.out.println("  请安装Python 3.x并添加到系统PATH");
            return;
        }
        System.out.println("✓ 找到Python: " + pythonCmd);

        // 查找脚本
        System.out.println("\n查找识别脚本...");
        String scriptPath = findScriptPath();
        if (scriptPath == null) {
            System.out.println("✗ 未找到识别脚本 image_recognition.py");
            return;
        }
        System.out.println("✓ 找到脚本: " + scriptPath);

        // 获取支持的分类
        System.out.println("\n获取支持的分类...");
        List<String> categories = getSupportedCategories();
        System.out.println("✓ 支持 " + categories.size() + " 个分类:");
        for (String category : categories) {
            System.out.println("  - " + category);
        }

        System.out.println("\n测试完成！");
        System.out.println("使用方法：调用 AIRecognitionClient.recognizeImage(imagePath)");
    }
}
