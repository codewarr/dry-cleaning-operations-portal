package ui;

import store.OrderStore;
import model.Order;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginPanel extends JPanel {
    private final OrderStore store;
    private final Runnable onToggleTheme;
    private final Runnable onStaffOpen;
    private final CustomerLoginListener onCustomerLogin;

    private final JPanel topBar;
    private final JButton themeBtn;
    private final JButton staffBtn;

    private final JPanel cardPanel;
    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final JLabel orderLabel;
    private final JTextField orderField;
    private final JLabel phoneLabel;
    private final JTextField phoneField;
    private final JButton lookupBtn;
    private final JLabel errorLabel;

    private final JPanel sampleBox;
    private final JLabel sampleTitleLabel;
    private final JLabel sampleInfoLabel;

    @FunctionalInterface
    public interface CustomerLoginListener {
        void onLoginSuccess(Order order);
    }

    public LoginPanel(OrderStore store,
                      CustomerLoginListener onCustomerLogin,
                      Runnable onStaffOpen,
                      Runnable onToggleTheme) {
        this.store = store;
        this.onCustomerLogin = onCustomerLogin;
        this.onStaffOpen = onStaffOpen;
        this.onToggleTheme = onToggleTheme;

        setLayout(new BorderLayout());

        // Top Bar
        topBar = new JPanel(new BorderLayout());
        topBar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel brandLabel = new JLabel("DRY CLEANING PORTAL");
        brandLabel.setFont(ThemeConfig.font(Font.BOLD, 12));
        brandLabel.setForeground(ThemeConfig.textSecondary());

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        themeBtn = new JButton("Dark Mode");
        themeBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        themeBtn.addActionListener(e -> {
            if (onToggleTheme != null) {
                onToggleTheme.run();
            }
            updateThemeButtonText();
            applyTheme();
        });

        staffBtn = new JButton("Staff Portal");
        staffBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        staffBtn.addActionListener(e -> {
            if (onStaffOpen != null) {
                onStaffOpen.run();
            }
        });

        rightActions.add(themeBtn);
        rightActions.add(staffBtn);

        topBar.add(brandLabel, BorderLayout.WEST);
        topBar.add(rightActions, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Center Wrapper
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel stackPanel = new JPanel();
        stackPanel.setLayout(new BoxLayout(stackPanel, BoxLayout.Y_AXIS));
        stackPanel.setOpaque(false);

        cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(new EmptyBorder(28, 32, 24, 32));
        cardPanel.setMaximumSize(new Dimension(420, 390));
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleLabel = new JLabel("Track Your Order");
        titleLabel.setFont(ThemeConfig.font(Font.BOLD, 22));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        subtitleLabel = new JLabel("Enter your order number and the last 4 digits of your phone.");
        subtitleLabel.setFont(ThemeConfig.font(Font.PLAIN, 13));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        orderLabel = new JLabel("ORDER NUMBER");
        orderLabel.setFont(ThemeConfig.font(Font.BOLD, 11));
        orderLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        orderField = new JTextField();
        orderField.setFont(ThemeConfig.font(Font.PLAIN, 15));
        orderField.setMaximumSize(new Dimension(360, 40));
        orderField.setAlignmentX(Component.LEFT_ALIGNMENT);

        phoneLabel = new JLabel("PHONE LAST 4 DIGITS");
        phoneLabel.setFont(ThemeConfig.font(Font.BOLD, 11));
        phoneLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        phoneField = new JTextField();
        phoneField.setFont(ThemeConfig.font(Font.PLAIN, 15));
        phoneField.setMaximumSize(new Dimension(360, 40));
        phoneField.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(ThemeConfig.font(Font.PLAIN, 12));
        errorLabel.setForeground(new Color(220, 38, 38));
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        lookupBtn = new JButton("Check Status");
        lookupBtn.setFont(ThemeConfig.font(Font.BOLD, 13));
        lookupBtn.setMaximumSize(new Dimension(360, 42));
        lookupBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable submitLookup = () -> {
            String orderNo = orderField.getText().trim();
            String phone4 = phoneField.getText().trim();

            if (orderNo.isEmpty() || phone4.length() != 4) {
                errorLabel.setText("Please enter an order number and 4-digit phone suffix.");
                return;
            }

            Order found = store.findByOrderAndPhone(orderNo, phone4);
            if (found != null) {
                errorLabel.setText(" ");
                orderField.setText("");
                phoneField.setText("");
                if (onCustomerLogin != null) {
                    onCustomerLogin.onLoginSuccess(found);
                }
            } else {
                errorLabel.setText("No matching order found. Check your order # and last 4 digits.");
            }
        };

        lookupBtn.addActionListener(e -> submitLookup.run());
        phoneField.addActionListener(e -> submitLookup.run());

        cardPanel.add(titleLabel);
        cardPanel.add(Box.createVerticalStrut(4));
        cardPanel.add(subtitleLabel);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(orderLabel);
        cardPanel.add(Box.createVerticalStrut(6));
        cardPanel.add(orderField);
        cardPanel.add(Box.createVerticalStrut(14));
        cardPanel.add(phoneLabel);
        cardPanel.add(Box.createVerticalStrut(6));
        cardPanel.add(phoneField);
        cardPanel.add(Box.createVerticalStrut(8));
        cardPanel.add(errorLabel);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(lookupBtn);

        // Sample Credentials Box for Testing
        sampleBox = new JPanel();
        sampleBox.setLayout(new BoxLayout(sampleBox, BoxLayout.Y_AXIS));
        sampleBox.setBorder(new EmptyBorder(14, 18, 14, 18));
        sampleBox.setMaximumSize(new Dimension(420, 125));
        sampleBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        sampleTitleLabel = new JLabel("SAMPLE TEST CREDENTIALS");
        sampleTitleLabel.setFont(ThemeConfig.font(Font.BOLD, 11));
        sampleTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sampleInfoLabel = new JLabel(
                "<html>" +
                        "Customer #1: Order <b>1001</b> &nbsp;|&nbsp; Last 4: <b>1234</b><br>" +
                        "Customer #2: Order <b>1002</b> &nbsp;|&nbsp; Last 4: <b>5678</b><br>" +
                        "Staff Portal: ID <b>staff</b> &nbsp;|&nbsp; Password: <b>1234</b>" +
                        "</html>"
        );
        sampleInfoLabel.setFont(ThemeConfig.font(Font.PLAIN, 12));
        sampleInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sampleBox.add(sampleTitleLabel);
        sampleBox.add(Box.createVerticalStrut(6));
        sampleBox.add(sampleInfoLabel);

        stackPanel.add(cardPanel);
        stackPanel.add(Box.createVerticalStrut(12));
        stackPanel.add(sampleBox);

        centerWrapper.add(stackPanel);
        add(centerWrapper, BorderLayout.CENTER);

        updateThemeButtonText();
        applyTheme();
    }

    private void updateThemeButtonText() {
        themeBtn.setText(ThemeConfig.isDarkMode() ? "Light Mode" : "Dark Mode");
    }

    public void applyTheme() {
        Color bg = ThemeConfig.bgPrimary();
        Color fg = ThemeConfig.textPrimary();
        Color muted = ThemeConfig.textSecondary();

        setBackground(bg);
        topBar.setBackground(ThemeConfig.bgHeader());
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeConfig.borderSubtle()),
                new EmptyBorder(12, 20, 12, 20)
        ));

        cardPanel.setBackground(ThemeConfig.bgHeader());
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1),
                new EmptyBorder(28, 32, 24, 32)
        ));

        sampleBox.setBackground(ThemeConfig.bgSurface());
        sampleBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1),
                new EmptyBorder(14, 18, 14, 18)
        ));

        titleLabel.setForeground(fg);
        subtitleLabel.setForeground(muted);
        orderLabel.setForeground(muted);
        phoneLabel.setForeground(muted);
        sampleTitleLabel.setForeground(muted);
        sampleInfoLabel.setForeground(fg);

        styleField(orderField, fg);
        styleField(phoneField, fg);

        ThemeConfig.styleBlueButton(lookupBtn);
        ThemeConfig.styleBlueButton(staffBtn);
        ThemeConfig.styleGhostButton(themeBtn);

        revalidate();
        repaint();
    }

    private void styleField(JTextField field, Color fg) {
        field.setBackground(ThemeConfig.bgSurface());
        field.setForeground(fg);
        field.setCaretColor(fg);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
    }
}