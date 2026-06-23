package com.office.shopping.controller;

import com.office.shopping.model.Message;
import com.office.shopping.model.User;
import com.office.shopping.service.MessageService;
import com.office.shopping.service.FriendService;
import com.office.shopping.controller.ButtonStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 消息面板类
 * 实现左右布局：左边为好友列表，右边为消息显示区域
 */
public class MessagePanel extends JPanel {

    private User currentUser;
    private MainController mainController;
    private MessageService messageService = new MessageService();
    private FriendService friendService = new FriendService();

    // 左侧组件
    private JPanel conversationPanel;
    private DefaultListModel<User> conversationListModel;
    private JList<User> conversationList;
    private User selectedUser;

    // 右侧组件
    private JPanel chatPanel;
    private JPanel messageDisplayPanel;
    private JScrollPane messageScrollPane;
    private JTextField inputField;
    private JButton sendButton;
    private JLabel chatTitleLabel;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public MessagePanel(MainController mainController, User currentUser) {
        this.mainController = mainController;
        this.currentUser = currentUser;
        initUI();
        loadConversations();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // 左侧：好友列表
        conversationPanel = new JPanel(new BorderLayout());
        conversationPanel.setPreferredSize(new Dimension(300, 0));
        conversationPanel.setBackground(Color.WHITE);
        conversationPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, new Color(230, 230, 235)));

        // 左侧标题栏
        JPanel conversationHeader = new JPanel(new BorderLayout());
        conversationHeader.setBackground(Color.WHITE);
        conversationHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 235)));
        JLabel conversationTitle = new JLabel("好友列表");
        conversationTitle.setFont(new Font("微软雅黑", Font.BOLD, 16));
        conversationTitle.setForeground(new Color(50, 50, 50));
        conversationTitle.setBorder(new EmptyBorder(15, 20, 15, 0));
        conversationHeader.add(conversationTitle, BorderLayout.WEST);
        conversationPanel.add(conversationHeader, BorderLayout.NORTH);

        // 好友列表
        conversationListModel = new DefaultListModel<>();
        conversationList = new JList<>(conversationListModel);
        conversationList.setCellRenderer(new ConversationListRenderer());
        conversationList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        conversationList.setBackground(Color.WHITE);
        conversationList.setBorder(null);
        conversationList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                User selected = conversationList.getSelectedValue();
                if (selected != null) {
                    selectConversation(selected);
                }
            }
        });
        JScrollPane conversationScrollPane = new JScrollPane(conversationList);
        conversationScrollPane.setBorder(null);
        conversationScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        conversationScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        conversationPanel.add(conversationScrollPane, BorderLayout.CENTER);

        // 右侧：聊天区域
        chatPanel = new JPanel(new BorderLayout());
        chatPanel.setBackground(Color.WHITE);

        // 聊天标题栏
        JPanel chatHeader = new JPanel(new BorderLayout());
        chatHeader.setBackground(Color.WHITE);
        chatHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 235)));
        chatTitleLabel = new JLabel("选择好友开始聊天");
        chatTitleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        chatTitleLabel.setForeground(new Color(50, 50, 50));
        chatTitleLabel.setBorder(new EmptyBorder(15, 20, 15, 0));
        chatHeader.add(chatTitleLabel, BorderLayout.WEST);
        chatPanel.add(chatHeader, BorderLayout.NORTH);

        // 消息显示区域
        messageDisplayPanel = new JPanel();
        messageDisplayPanel.setLayout(new BoxLayout(messageDisplayPanel, BoxLayout.Y_AXIS));
        messageDisplayPanel.setBackground(new Color(248, 248, 250));
        messageScrollPane = new JScrollPane(messageDisplayPanel);
        messageScrollPane.setBorder(null);
        messageScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        messageScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        chatPanel.add(messageScrollPane, BorderLayout.CENTER);

        // 输入区域 - 使用流式布局
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBackground(Color.WHITE);
        // 添加顶部分隔线和内边距（使用CompoundBorder组合）
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)), // 顶部分隔线
                BorderFactory.createEmptyBorder(10, 15, 10, 15) // 内边距
        ));

        // 最大输入字数（1000字）
        final int MAX_TEXT_LENGTH = 1000;

        // 使用JTextArea代替JTextField，支持换行和滚动
        JTextArea inputTextArea = new JTextArea();
        inputTextArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        inputTextArea.setBorder(null); // 去除边框
        inputTextArea.setBackground(Color.WHITE);
        inputTextArea.setLineWrap(true); // 自动换行
        inputTextArea.setWrapStyleWord(true); // 按单词换行
        inputTextArea.setRows(1); // 默认显示1行
        inputTextArea.setMaximumSize(new Dimension(500, 224)); // 最大宽度500px，约6行高度
        inputTextArea.setDocument(new javax.swing.text.PlainDocument() {
            @Override
            public void insertString(int offs, String str, javax.swing.text.AttributeSet a)
                    throws javax.swing.text.BadLocationException {
                if ((getLength() + str.length()) <= MAX_TEXT_LENGTH) {
                    super.insertString(offs, str, a);
                }
            }
        });

        // 添加滚动面板
        JScrollPane scrollPane = new JScrollPane(inputTextArea);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(500, 60));
        scrollPane.setMaximumSize(new Dimension(500, 224));

        // 字数统计标签（显示在图片按钮左侧）
        JLabel wordCountLabel = new JLabel("0/" + MAX_TEXT_LENGTH + "字");
        wordCountLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        wordCountLabel.setForeground(new Color(150, 150, 150));

        // 按钮面板（包含字数标签、图片按钮、发送按钮）
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        // 图片选择按钮（绿色）
        JButton imageButton = new JButton("图片");
        imageButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        imageButton.setBackground(new Color(34, 197, 94)); // 绿色背景
        imageButton.setForeground(Color.WHITE);
        imageButton.setPreferredSize(new Dimension(70, 44));
        imageButton.addActionListener(e -> selectAndSendImage());

        sendButton = new JButton("发送");
        ButtonStyle.setPrimaryStyle(sendButton);
        sendButton.setPreferredSize(new Dimension(85, 44));
        sendButton.addActionListener(e -> {
            String content = inputTextArea.getText().trim();
            if (!content.isEmpty() && selectedUser != null) {
                sendMessage(content);
                inputTextArea.setText("");
                inputTextArea.setRows(1);
                wordCountLabel.setText("0/" + MAX_TEXT_LENGTH + "字");
            }
        });

        // 按顺序添加：字数标签、图片按钮、发送按钮
        buttonPanel.add(wordCountLabel);
        buttonPanel.add(imageButton);
        buttonPanel.add(sendButton);

        // 输入框在左上方，按钮在右下方
        JPanel mainContent = new JPanel(new BorderLayout(15, 0));
        mainContent.setBackground(Color.WHITE);
        mainContent.add(scrollPane, BorderLayout.WEST);
        mainContent.add(buttonPanel, BorderLayout.EAST);

        inputPanel.add(mainContent);
        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        // 监听文本变化，动态调整行数和字数显示
        inputTextArea.addCaretListener(e -> {
            int lineCount = inputTextArea.getLineCount();
            int maxLines = 6;
            if (lineCount > maxLines) {
                inputTextArea.setRows(maxLines);
            } else {
                inputTextArea.setRows(Math.max(1, lineCount));
            }
            // 更新字数统计
            wordCountLabel.setText(inputTextArea.getText().length() + "/" + MAX_TEXT_LENGTH + "字");
            inputPanel.revalidate();
            inputPanel.repaint();
        });

        // 添加分隔面板
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, conversationPanel, chatPanel);
        splitPane.setDividerLocation(300);
        splitPane.setDividerSize(2);
        splitPane.setEnabled(false); // 禁止拖动分隔条
        add(splitPane, BorderLayout.CENTER);
    }

    /**
     * 加载好友列表
     */
    private void loadConversations() {
        conversationListModel.clear();
        List<User> friends = friendService.getFriends(currentUser.getId());
        for (User user : friends) {
            conversationListModel.addElement(user);
        }

        // 如果没有好友，显示提示
        if (friends.isEmpty()) {
            chatTitleLabel.setText("暂无好友");
            messageDisplayPanel.removeAll();
            JLabel emptyLabel = new JLabel("暂无好友，请添加好友", JLabel.CENTER);
            emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            emptyLabel.setForeground(new Color(150, 150, 150));
            emptyLabel.setBorder(new EmptyBorder(200, 0, 0, 0));
            messageDisplayPanel.add(emptyLabel);
            messageDisplayPanel.revalidate();
            messageDisplayPanel.repaint();
        }
    }

    /**
     * 选择对话
     */
    private void selectConversation(User user) {
        selectedUser = user;
        chatTitleLabel.setText(user.getName() + " (" + user.getRole() + ")");
        loadMessages(user.getId());
    }

    /**
     * 加载消息
     */
    private void loadMessages(int otherUserId) {
        messageDisplayPanel.removeAll();

        List<Message> messages = messageService.getMessagesBetweenUsers(currentUser.getId(), otherUserId);

        for (Message message : messages) {
            addMessageBubble(message);
        }

        messageDisplayPanel.revalidate();
        messageDisplayPanel.repaint();

        // 滚动到底部（最新消息在底部，默认显示最新的消息）
        SwingUtilities.invokeLater(() -> {
            JScrollBar verticalBar = messageScrollPane.getVerticalScrollBar();
            verticalBar.setValue(verticalBar.getMaximum());
        });
    }

    /**
     * 添加消息气泡
     */
    private void addMessageBubble(Message message) {
        boolean isSentByMe = message.getSenderId() == currentUser.getId();

        JPanel bubblePanel = new JPanel(new FlowLayout(isSentByMe ? FlowLayout.RIGHT : FlowLayout.LEFT));
        bubblePanel.setBorder(new EmptyBorder(8, 15, 8, 15));
        bubblePanel.setBackground(new Color(248, 248, 250));

        JPanel bubble = new JPanel();
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setMaximumSize(new Dimension(400, Integer.MAX_VALUE)); // 限制最大宽度

        // 根据消息类型显示不同内容
        if ("image".equals(message.getMessageType()) && message.getContent() != null
                && !message.getContent().isEmpty()) {
            // 图片消息 - 使用content字段存储图片路径
            JLabel imageLabel = new JLabel();
            try {
                BufferedImage originalImage = ImageIO.read(new File(message.getContent()));
                if (originalImage != null) {
                    // 缩放图片到适合显示的大小
                    int maxWidth = 250;
                    int maxHeight = 250;
                    int originalWidth = originalImage.getWidth();
                    int originalHeight = originalImage.getHeight();

                    // 计算缩放比例
                    double scale = Math.min((double) maxWidth / originalWidth, (double) maxHeight / originalHeight);
                    if (scale > 1)
                        scale = 1; // 不放大小图片

                    int scaledWidth = (int) (originalWidth * scale);
                    int scaledHeight = (int) (originalHeight * scale);

                    Image scaledImage = originalImage.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
                    imageLabel.setIcon(new ImageIcon(scaledImage));
                    imageLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
                } else {
                    imageLabel.setText("[图片加载失败]");
                    imageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
                }
            } catch (IOException e) {
                imageLabel.setText("[图片加载失败]");
                imageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            }
            imageLabel.setAlignmentX(isSentByMe ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
            imageLabel.setOpaque(false);
            bubble.add(imageLabel);
        } else {
            // 文本消息
            String content = message.getContent();
            content = content.replace("\n", "<br/>").replace(" ", "&nbsp;");
            JLabel contentLabel = new JLabel(
                    "<html><body style='padding:0;margin:0;max-width:380px;word-wrap:break-word;'>"
                            + content + "</body></html>");
            contentLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            contentLabel.setBorder(new EmptyBorder(12, 16, 12, 16));
            contentLabel.setAlignmentX(isSentByMe ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
            contentLabel.setOpaque(false);
            bubble.add(contentLabel);
        }

        // 时间
        JLabel timeLabel = new JLabel(dateFormat.format(message.getSendTime()));
        timeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        timeLabel.setForeground(new Color(150, 150, 150));
        timeLabel.setAlignmentX(isSentByMe ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        timeLabel.setBorder(new EmptyBorder(2, 16, 8, 16));

        if (isSentByMe) {
            bubble.setBackground(new Color(66, 153, 225));
            timeLabel.setForeground(Color.WHITE); // 发送者时间显示白色
        } else {
            bubble.setBackground(Color.WHITE);
            bubble.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        }

        bubble.add(timeLabel);

        // 设置圆角边框
        if (isSentByMe) {
            bubble.setBorder(BorderFactory.createCompoundBorder(
                    bubble.getBorder(),
                    BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        } else {
            bubble.setBorder(BorderFactory.createCompoundBorder(
                    bubble.getBorder(),
                    BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        }

        bubblePanel.add(bubble);
        messageDisplayPanel.add(bubblePanel);
    }

    /**
     * 发送消息
     */
    private void sendMessage(String content) {
        if (content.isEmpty() || selectedUser == null) {
            return;
        }

        int messageId = messageService.sendMessage(currentUser.getId(), selectedUser.getId(), content);
        if (messageId > 0) {
            // 创建消息对象用于显示
            Message message = new Message();
            message.setId(messageId);
            message.setSenderId(currentUser.getId());
            message.setReceiverId(selectedUser.getId());
            message.setContent(content);
            message.setSendTime(new Timestamp(System.currentTimeMillis()));
            message.setRead(true);
            message.setMessageType("text");

            User sender = new User();
            sender.setId(currentUser.getId());
            sender.setName(currentUser.getName());
            message.setSender(sender);

            User receiver = new User();
            receiver.setId(selectedUser.getId());
            receiver.setName(selectedUser.getName());
            message.setReceiver(receiver);

            addMessageBubble(message);
            messageDisplayPanel.revalidate();
            messageDisplayPanel.repaint();

            // 滚动到底部
            SwingUtilities.invokeLater(() -> {
                JScrollBar verticalBar = messageScrollPane.getVerticalScrollBar();
                verticalBar.setValue(verticalBar.getMaximum());
            });
        }
    }

    /**
     * 选择并发送图片
     */
    private void selectAndSendImage() {
        if (selectedUser == null) {
            JOptionPane.showMessageDialog(this, "请先选择好友", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择图片");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        fileChooser.setMultiSelectionEnabled(true);

        // 设置文件过滤器
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "图片文件 (*.jpg, *.jpeg, *.png, *.gif, *.bmp)",
                "jpg", "jpeg", "png", "gif", "bmp");
        fileChooser.setFileFilter(filter);

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] selectedFiles = fileChooser.getSelectedFiles();

            // 如果选择的是单个文件夹
            if (selectedFiles.length == 1 && selectedFiles[0].isDirectory()) {
                File folder = selectedFiles[0];
                File[] imageFiles = folder.listFiles((dir, name) -> {
                    String lowerName = name.toLowerCase();
                    return lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") ||
                            lowerName.endsWith(".png") || lowerName.endsWith(".gif") ||
                            lowerName.endsWith(".bmp");
                });

                if (imageFiles != null && imageFiles.length > 0) {
                    for (File imageFile : imageFiles) {
                        sendImageFile(imageFile);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "该文件夹中没有图片文件", "提示", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                // 处理选中的文件
                for (File file : selectedFiles) {
                    if (file.isFile()) {
                        sendImageFile(file);
                    }
                }
            }
        }
    }

    /**
     * 发送单个图片文件
     */
    private void sendImageFile(File imageFile) {
        try {
            // 读取原始图片
            BufferedImage originalImage = ImageIO.read(imageFile);
            if (originalImage == null) {
                JOptionPane.showMessageDialog(this, "无法读取图片: " + imageFile.getName(), "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 计算缩放比例（尽量在250x250的方框内，保持横宽比）
            int maxWidth = 250;
            int maxHeight = 250;
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();

            double scale = Math.min((double) maxWidth / originalWidth, (double) maxHeight / originalHeight);
            if (scale > 1)
                scale = 1; // 不放大小图片

            int scaledWidth = (int) (originalWidth * scale);
            int scaledHeight = (int) (originalHeight * scale);

            // 创建缩放后的图片
            BufferedImage scaledImage = new BufferedImage(scaledWidth, scaledHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = scaledImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(originalImage, 0, 0, scaledWidth, scaledHeight, null);
            g2d.dispose();

            // 确保目标文件夹存在
            Path targetDir = Paths.get("src/com/office/shopping/data/mas_photo");
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            // 保存图片为PNG格式，文件名为消息ID.png（使用时间戳避免冲突）
            long timestamp = System.currentTimeMillis();
            String fileName = timestamp + ".png";
            Path targetPath = targetDir.resolve(fileName);
            ImageIO.write(scaledImage, "png", targetPath.toFile());

            String imagePath = targetPath.toString();

            // 发送图片消息（直接传递图片路径作为content）
            int messageId = messageService.sendImageMessage(currentUser.getId(), selectedUser.getId(), imagePath);
            if (messageId > 0) {
                // 创建消息对象用于显示
                Message message = new Message();
                message.setId(messageId);
                message.setSenderId(currentUser.getId());
                message.setReceiverId(selectedUser.getId());
                message.setContent(imagePath); // 使用content字段存储图片路径
                message.setSendTime(new Timestamp(System.currentTimeMillis()));
                message.setRead(true);
                message.setMessageType("image");

                User sender = new User();
                sender.setId(currentUser.getId());
                sender.setName(currentUser.getName());
                message.setSender(sender);

                User receiver = new User();
                receiver.setId(selectedUser.getId());
                receiver.setName(selectedUser.getName());
                message.setReceiver(receiver);

                addMessageBubble(message);
                messageDisplayPanel.revalidate();
                messageDisplayPanel.repaint();

                // 滚动到底部
                SwingUtilities.invokeLater(() -> {
                    JScrollBar verticalBar = messageScrollPane.getVerticalScrollBar();
                    verticalBar.setValue(verticalBar.getMaximum());
                });
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "发送图片失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 对话列表渲染器
     */
    private class ConversationListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            if (value instanceof User) {
                User user = (User) value;
                setText(user.getName() + " (" + user.getRole() + ")");
                setFont(new Font("微软雅黑", Font.PLAIN, 14));

                // 显示未读数量
                int unreadCount = messageService.getUnreadCountWithUser(currentUser.getId(), user.getId());
                if (unreadCount > 0) {
                    setText(getText() + " (" + unreadCount + ")");
                    setForeground(new Color(66, 153, 225));
                } else {
                    setForeground(Color.BLACK);
                }

                if (isSelected) {
                    setBackground(new Color(240, 245, 255));
                } else {
                    setBackground(Color.WHITE);
                }

                setBorder(new EmptyBorder(12, 15, 12, 15));
            }

            return this;
        }
    }
}
