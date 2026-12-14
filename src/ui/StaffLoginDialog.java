package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class StaffLoginDialog extends JDialog {
    private boolean authenticated = false;

    public StaffLoginDialog(Frame owner, String validStaffId, String validPassword) {
        super(owner, "Staff Sign In", true);
        setSize(380, 270);
        setLocationRelativeTo(owner);
        setResizable(false);

        Color bg = ThemeConfig.bgPrimary();
        Color fg = ThemeConfig.textPrimary();

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(bg);
        root.setBorder(new EmptyBorder(24, 24, 20, 24));

        JLabel caption = new JLabel("STAFF PORTAL");
        caption.setFont(ThemeConfig.font(Font.BOLD, 11));
        caption.setForeground(ThemeConfig.textSecondary());
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Sign In");
        title.setFont(ThemeConfig.font(Font.BOLD, 20));
        title.setForeground(fg);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel idLabel = new JLabel("STAFF ID");
        idLabel.setFont(ThemeConfig.font(Font.BOLD, 11));
        idLabel.setForeground(ThemeConfig.textSecondary());
        idLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField idField = new JTextField();
        idField.setFont(ThemeConfig.font(Font.PLAIN, 14));
        idField.setBackground(ThemeConfig.bgSurface());
        idField.setForeground(fg);
        idField.setCaretColor(fg);
        idField.setMaximumSize(new Dimension(320, 38));
        idField.setAlignmentX(Component.LEFT_ALIGNMENT);
        idField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JLabel pwLabel = new JLabel("PASSWORD");
        pwLabel.setFont(ThemeConfig.font(Font.BOLD, 11));
        pwLabel.setForeground(ThemeConfig.textSecondary());
        pwLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField pwField = new JPasswordField();
        pwField.setFont(ThemeConfig.font(Font.PLAIN, 14));
        pwField.setBackground(ThemeConfig.bgSurface());
        pwField.setForeground(fg);
        pwField.setCaretColor(fg);
        pwField.setMaximumSize(new Dimension(320, 38));
        pwField.setAlignmentX(Component.LEFT_ALIGNMENT);
        pwField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(bg);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(320, 40));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        ThemeConfig.styleGhostButton(cancelBtn);

        JButton loginBtn = new JButton("Sign In");
        loginBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        ThemeConfig.styleBlueButton(loginBtn);

        Runnable attemptAuth = () -> {
            String enteredId = idField.getText().trim();
            String enteredPw = new String(pwField.getPassword());

            if (enteredId.equals(validStaffId) && enteredPw.equals(validPassword)) {
                authenticated = true;
                dispose();
            } else {
                pwField.setText("");
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid Staff ID or password.",
                        "Authentication Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        };

        cancelBtn.addActionListener(e -> dispose());
        loginBtn.addActionListener(e -> attemptAuth.run());
        pwField.addActionListener(e -> attemptAuth.run());

        btnRow.add(cancelBtn);
        btnRow.add(loginBtn);

        root.add(caption);
        root.add(Box.createVerticalStrut(2));
        root.add(title);
        root.add(Box.createVerticalStrut(14));
        root.add(idLabel);
        root.add(Box.createVerticalStrut(4));
        root.add(idField);
        root.add(Box.createVerticalStrut(10));
        root.add(pwLabel);
        root.add(Box.createVerticalStrut(4));
        root.add(pwField);
        root.add(Box.createVerticalStrut(16));
        root.add(btnRow);

        setContentPane(root);
    }

    public boolean isAuthenticated() {
        return authenticated;
    }
}