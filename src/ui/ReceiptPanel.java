package ui;

import model.Order;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

public class ReceiptPanel extends JPanel {
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);

    private Order currentOrder;
    private final JLabel statusBlinkLabel;
    private final JLabel fileBadgeLabel;
    private final JLabel receiptImageLabel;
    private final JTextArea receiptTextArea;
    private final JScrollPane receiptScrollPane;
    private final Timer blinkTimer;
    private boolean blinkVisible = true;

    public ReceiptPanel() {
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(24, 24, 24, 24));

        statusBlinkLabel = new JLabel("Receipt Updating", SwingConstants.CENTER);
        statusBlinkLabel.setFont(ThemeConfig.font(Font.BOLD, 20));
        statusBlinkLabel.setForeground(ACCENT_BLUE);

        fileBadgeLabel = new JLabel("", SwingConstants.LEFT);
        fileBadgeLabel.setFont(ThemeConfig.font(Font.BOLD, 12));

        receiptImageLabel = new JLabel("", SwingConstants.CENTER);

        receiptTextArea = new JTextArea();
        receiptTextArea.setEditable(false);
        receiptTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        receiptTextArea.setMargin(new Insets(14, 14, 14, 14));
        receiptTextArea.setLineWrap(true);
        receiptTextArea.setWrapStyleWord(true);

        receiptScrollPane = new JScrollPane(receiptTextArea);

        blinkTimer = new Timer(550, e -> {
            if (currentOrder != null && !currentOrder.isReceiptUploaded()) {
                blinkVisible = !blinkVisible;
                statusBlinkLabel.setText(blinkVisible ? "Receipt Updating" : " ");
            }
        });
        blinkTimer.start();

        applyTheme();
    }

    public ReceiptPanel(Order order) {
        this();
        loadOrder(order);
    }

    public void stopAnimation() {
        if (blinkTimer != null) {
            blinkTimer.stop();
        }
    }

    public void loadOrder(Order order) {
        this.currentOrder = order;
        removeAll();

        if (order == null || !order.isReceiptUploaded()) {
            blinkVisible = true;
            statusBlinkLabel.setText("Receipt Updating");
            add(statusBlinkLabel, BorderLayout.CENTER);
            if (blinkTimer != null && !blinkTimer.isRunning()) {
                blinkTimer.start();
            }
        } else {
            if (blinkTimer != null) {
                blinkTimer.stop();
            }
            JPanel content = new JPanel(new BorderLayout(0, 10));
            content.setOpaque(false);

            String filePath = order.getReceiptFilePath();
            if (filePath != null && !filePath.isEmpty() && new File(filePath).exists()) {
                File f = new File(filePath);
                fileBadgeLabel.setText("Attached Receipt: " + f.getName());
                content.add(fileBadgeLabel, BorderLayout.NORTH);

                String lower = f.getName().toLowerCase();
                if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".gif")) {
                    ImageIcon raw = new ImageIcon(filePath);
                    if (raw.getIconWidth() > 0) {
                        Image scaled = raw.getImage().getScaledInstance(340, -1, Image.SCALE_SMOOTH);
                        receiptImageLabel.setIcon(new ImageIcon(scaled));
                        content.add(receiptImageLabel, BorderLayout.CENTER);
                    }
                }
            } else {
                receiptImageLabel.setIcon(null);
            }

            if (order.getReceiptInfo() != null && !order.getReceiptInfo().isBlank()) {
                receiptTextArea.setText(order.getReceiptInfo());
                receiptTextArea.setCaretPosition(0);
                content.add(receiptScrollPane, BorderLayout.SOUTH);
            }

            add(content, BorderLayout.CENTER);
        }

        applyTheme();
        revalidate();
        repaint();
    }

    public void applyTheme() {
        setBackground(ThemeConfig.bgPrimary());
        statusBlinkLabel.setForeground(ACCENT_BLUE);
        fileBadgeLabel.setForeground(ThemeConfig.textSecondary());
        receiptTextArea.setBackground(ThemeConfig.bgHeader());
        receiptTextArea.setForeground(ThemeConfig.textPrimary());
        receiptScrollPane.setBorder(BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1));
        repaint();
    }
}