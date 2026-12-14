package ui;

import model.Order;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainCustomerFrame extends JPanel {
    private final CardLayout tabLayout = new CardLayout();
    private final JPanel tabContent = new JPanel(tabLayout);
    private final JPanel collapsibleMenu = new JPanel(new GridLayout(1, 4, 6, 0));
    private final JLabel titleLabel = new JLabel("Order Status", SwingConstants.CENTER);

    private final JPanel topWrapper;
    private final JPanel header;
    private final JButton menuBtn;
    private final JButton exitBtn;

    private Order currentOrder;
    private String currentCardKey = "STATUS";
    private OrderStatusPanel statusPanel;
    private ReceiptPanel receiptPanel;

    public MainCustomerFrame(Runnable onExit) {
        setLayout(new BorderLayout());

        topWrapper = new JPanel();
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));

        header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        menuBtn = new JButton("Menu");
        menuBtn.setFont(ThemeConfig.font(Font.BOLD, 12));

        titleLabel.setFont(ThemeConfig.font(Font.BOLD, 16));

        exitBtn = new JButton("Exit");
        exitBtn.setFont(ThemeConfig.font(Font.BOLD, 12));

        header.add(menuBtn, BorderLayout.WEST);
        header.add(titleLabel, BorderLayout.CENTER);
        header.add(exitBtn, BorderLayout.EAST);

        collapsibleMenu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, ThemeConfig.borderSubtle()),
                new EmptyBorder(8, 12, 8, 12)
        ));
        collapsibleMenu.setVisible(false);

        collapsibleMenu.add(makeMenuButton("Status", "Order Status", "STATUS"));
        collapsibleMenu.add(makeMenuButton("Receipt", "Receipt", "RECEIPT"));
        collapsibleMenu.add(makeMenuButton("Inspection", "Inspection", "INSPECTION"));
        collapsibleMenu.add(makeMenuButton("Q&A", "Q&A", "QNA"));

        menuBtn.addActionListener(e -> {
            collapsibleMenu.setVisible(!collapsibleMenu.isVisible());
            topWrapper.revalidate();
            topWrapper.repaint();
        });

        exitBtn.addActionListener(e -> {
            stopAnimations();
            collapsibleMenu.setVisible(false);
            onExit.run();
        });

        topWrapper.add(header);
        topWrapper.add(collapsibleMenu);
        add(topWrapper, BorderLayout.NORTH);
        add(tabContent, BorderLayout.CENTER);

        applyTheme();
    }

    private JButton makeMenuButton(String shortLabel, String fullTitle, String cardKey) {
        JButton btn = new JButton(shortLabel);
        btn.setFont(ThemeConfig.font(Font.BOLD, 11));
        ThemeConfig.styleBlueButton(btn);
        btn.addActionListener(e -> {
            currentCardKey = cardKey;
            titleLabel.setText(fullTitle);
            tabLayout.show(tabContent, cardKey);
            collapsibleMenu.setVisible(false);
        });
        return btn;
    }

    public void loadOrder(Order order) {
        this.currentOrder = order;
        this.currentCardKey = "STATUS";
        titleLabel.setText("Order Status");
        collapsibleMenu.setVisible(false);
        rebuildTabs(currentCardKey);
    }

    public void applyTheme() {
        setBackground(ThemeConfig.bgPrimary());
        topWrapper.setBackground(ThemeConfig.bgPrimary());
        header.setBackground(ThemeConfig.bgHeader());
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeConfig.borderSubtle()),
                new EmptyBorder(12, 16, 12, 16)
        ));
        collapsibleMenu.setBackground(ThemeConfig.bgMenu());
        collapsibleMenu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeConfig.borderSubtle()),
                new EmptyBorder(8, 12, 8, 12)
        ));
        tabContent.setBackground(ThemeConfig.bgPrimary());

        titleLabel.setForeground(ThemeConfig.textPrimary());
        ThemeConfig.styleBlueButton(menuBtn);
        ThemeConfig.styleBlueButton(exitBtn);

        for (Component comp : collapsibleMenu.getComponents()) {
            if (comp instanceof JButton btn) {
                ThemeConfig.styleBlueButton(btn);
            }
        }

        if (currentOrder != null) {
            rebuildTabs(currentCardKey);
        }

        revalidate();
        repaint();
    }

    private void rebuildTabs(String targetCard) {
        stopAnimations();
        tabContent.removeAll();

        statusPanel = new OrderStatusPanel(currentOrder);
        receiptPanel = new ReceiptPanel(currentOrder);
        InspectionPanel inspectionPanel = new InspectionPanel(currentOrder);
        QnaPanel qnaPanel = new QnaPanel(currentOrder);

        tabContent.add(statusPanel, "STATUS");
        tabContent.add(receiptPanel, "RECEIPT");
        tabContent.add(inspectionPanel, "INSPECTION");
        tabContent.add(qnaPanel, "QNA");

        tabLayout.show(tabContent, targetCard);
        tabContent.revalidate();
        tabContent.repaint();
    }

    public void stopAnimations() {
        if (statusPanel != null) {
            statusPanel.stopAnimation();
        }
        if (receiptPanel != null) {
            receiptPanel.stopAnimation();
        }
    }
}