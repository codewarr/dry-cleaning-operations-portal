package ui;

import model.ChatMessage;
import model.Order;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class QnaPanel extends JPanel {

    public QnaPanel(Order order) {
        setLayout(new BorderLayout(0, 12));
        setBackground(ThemeConfig.bgPrimary());
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel chatList = new JPanel();
        chatList.setLayout(new BoxLayout(chatList, BoxLayout.Y_AXIS));
        chatList.setBackground(ThemeConfig.bgPrimary());

        Runnable renderMessages = () -> {
            chatList.removeAll();
            for (ChatMessage msg : order.getMessages()) {
                JPanel wrapper = new JPanel(new FlowLayout(msg.isCustomer() ? FlowLayout.RIGHT : FlowLayout.LEFT, 4, 4));
                wrapper.setBackground(ThemeConfig.bgPrimary());

                JLabel bubble = new JLabel("<html><div style='width: 220px; line-height: 1.4;'>" + msg.getText() + "</div></html>");
                bubble.setOpaque(true);
                bubble.setFont(ThemeConfig.font(Font.PLAIN, 13));
                bubble.setBorder(new EmptyBorder(10, 14, 10, 14));
                if (msg.isCustomer()) {
                    bubble.setBackground(ThemeConfig.bubbleCustomerBg());
                    bubble.setForeground(Color.WHITE);
                } else {
                    bubble.setBackground(ThemeConfig.bubbleStaffBg());
                    bubble.setForeground(ThemeConfig.bubbleStaffText());
                }

                wrapper.add(bubble);
                chatList.add(wrapper);
            }
            chatList.revalidate();
            chatList.repaint();
        };

        renderMessages.run();

        JScrollPane scrollPane = new JScrollPane(chatList);
        scrollPane.setBorder(BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1));

        JPanel inputBar = new JPanel(new BorderLayout(8, 0));
        inputBar.setBackground(ThemeConfig.bgPrimary());

        JTextField inputField = new JTextField();
        inputField.setFont(ThemeConfig.font(Font.PLAIN, 14));
        inputField.setBackground(ThemeConfig.bgSurface());
        inputField.setForeground(ThemeConfig.textPrimary());
        inputField.setCaretColor(ThemeConfig.textPrimary());
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JButton sendBtn = new JButton("Send");
        sendBtn.setFont(ThemeConfig.font(Font.BOLD, 13));
        ThemeConfig.styleBlueButton(sendBtn);

        Runnable sendAction = () -> {
            String text = inputField.getText().trim();
            if (!text.isEmpty()) {
                order.getMessages().add(new ChatMessage(true, text));
                inputField.setText("");
                renderMessages.run();
                System.out.println("[SMS Alert Trigger] Order #" + order.getOrderNumber() + " - New customer question: " + text);
            }
        };

        sendBtn.addActionListener(e -> sendAction.run());
        inputField.addActionListener(e -> sendAction.run());

        inputBar.add(inputField, BorderLayout.CENTER);
        inputBar.add(sendBtn, BorderLayout.EAST);

        add(scrollPane, BorderLayout.CENTER);
        add(inputBar, BorderLayout.SOUTH);
    }
}