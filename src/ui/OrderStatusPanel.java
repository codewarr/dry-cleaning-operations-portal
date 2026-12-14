package ui;

import model.Order;
import store.OrderStage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class OrderStatusPanel extends JPanel {
    private Timer blinkTimer;

    public OrderStatusPanel(Order order) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(ThemeConfig.bgPrimary());
        setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel caption = new JLabel("PROGRESS");
        caption.setFont(ThemeConfig.font(Font.BOLD, 11));
        caption.setForeground(ThemeConfig.textSecondary());
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel header = new JLabel("Order #" + order.getOrderNumber());
        header.setFont(ThemeConfig.font(Font.BOLD, 22));
        header.setForeground(ThemeConfig.textPrimary());
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(caption);
        add(Box.createVerticalStrut(4));
        add(header);
        add(Box.createVerticalStrut(24));

        OrderStage[] stages = OrderStage.values();
        JLabel[] iconLabels = new JLabel[stages.length];
        int activeIndex = order.getStage().ordinal();

        for (int i = 0; i < stages.length; i++) {
            boolean isCurrent = (i == activeIndex);

            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    ThemeConfig.enableAntiAliasing(g2);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                }
            };
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(440, 58));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            if (isCurrent) {
                row.setBackground(ThemeConfig.bgCardActive());
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeConfig.accentPrimary(), 1),
                        new EmptyBorder(2, 6, 2, 6)
                ));
            } else {
                row.setBackground(ThemeConfig.bgCardInactive());
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1),
                        new EmptyBorder(2, 6, 2, 6)
                ));
            }

            JLabel iconLabel = new JLabel(isCurrent ? stages[i].getActiveIcon() : "•");
            iconLabel.setFont(ThemeConfig.font(Font.BOLD, isCurrent ? 18 : 16));
            iconLabel.setPreferredSize(new Dimension(28, 28));
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
            iconLabel.setForeground(isCurrent ? ThemeConfig.textActiveHighlight() : ThemeConfig.textMuted());
            iconLabels[i] = iconLabel;

            JLabel textLabel = new JLabel(stages[i].getLabel());
            textLabel.setFont(ThemeConfig.font(isCurrent ? Font.BOLD : Font.PLAIN, 15));
            textLabel.setForeground(isCurrent ? ThemeConfig.textActiveHighlight() : ThemeConfig.textMuted());

            row.add(iconLabel);
            row.add(textLabel);
            add(row);
            add(Box.createVerticalStrut(12));
        }

        blinkTimer = new Timer(560, e -> {
            JLabel target = iconLabels[activeIndex];
            target.setVisible(!target.isVisible());
        });
        blinkTimer.start();
    }

    public void stopAnimation() {
        if (blinkTimer != null) {
            blinkTimer.stop();
        }
    }
}