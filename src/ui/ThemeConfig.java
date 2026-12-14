package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ThemeConfig {
    private static boolean darkMode = false;

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void setDarkMode(boolean dark) {
        darkMode = dark;
    }

    // Modern sans-serif stack with crisp rendering
    public static Font font(int style, int size) {
        String[] candidates = {"Inter", "SF Pro Text", "Helvetica Neue", "SansSerif"};
        String chosen = "SansSerif";
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] installed = ge.getAvailableFontFamilyNames();
        for (String candidate : candidates) {
            for (String font : installed) {
                if (font.equalsIgnoreCase(candidate)) {
                    chosen = candidate;
                    break;
                }
            }
            if (!chosen.equals("SansSerif")) {
                break;
            }
        }
        return new Font(chosen, style, size);
    }

    public static void enableAntiAliasing(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
    }

    // Minimalist Light & Dark Palette
    public static Color bgPrimary() {
        return darkMode ? new Color(18, 20, 24) : new Color(252, 252, 253);
    }

    public static Color bgHeader() {
        return darkMode ? new Color(22, 25, 30) : Color.WHITE;
    }

    public static Color bgMenu() {
        return darkMode ? new Color(27, 30, 36) : new Color(247, 248, 250);
    }

    public static Color bgSurface() {
        return darkMode ? new Color(26, 29, 35) : new Color(245, 246, 248);
    }

    public static Color bgCardInactive() {
        return darkMode ? new Color(24, 27, 32) : Color.WHITE;
    }

    public static Color bgCardActive() {
        return darkMode ? new Color(28, 44, 68) : new Color(239, 246, 255);
    }

    public static Color bgWaiting() {
        return darkMode ? new Color(36, 32, 22) : new Color(250, 248, 242);
    }

    public static Color borderWaiting() {
        return darkMode ? new Color(125, 105, 55) : new Color(224, 212, 178);
    }

    public static Color borderSubtle() {
        return darkMode ? new Color(42, 47, 56) : new Color(228, 230, 235);
    }

    public static Color textPrimary() {
        return darkMode ? new Color(238, 240, 244) : new Color(17, 24, 39);
    }

    public static Color textSecondary() {
        return darkMode ? new Color(156, 163, 175) : new Color(107, 114, 128);
    }

    public static Color textMuted() {
        return darkMode ? new Color(92, 99, 112) : new Color(165, 170, 178);
    }

    public static Color textActiveHighlight() {
        return darkMode ? new Color(147, 197, 253) : new Color(29, 78, 216);
    }

    public static Color textWaiting() {
        return darkMode ? new Color(235, 200, 115) : new Color(120, 95, 35);
    }

    // Crisp minimalist blue with black ink as requested
    public static Color accentPrimary() {
        return darkMode ? new Color(110, 170, 255) : new Color(118, 175, 255);
    }

    public static Color bubbleCustomerBg() {
        return darkMode ? new Color(52, 112, 205) : new Color(37, 99, 235);
    }

    public static Color bubbleStaffBg() {
        return darkMode ? new Color(34, 38, 46) : new Color(241, 243, 246);
    }

    public static Color bubbleStaffText() {
        return darkMode ? new Color(229, 231, 235) : new Color(17, 24, 39);
    }

    public static void styleBlueButton(JButton btn) {
        btn.setBackground(accentPrimary());
        btn.setForeground(Color.BLACK);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
    }

    public static void styleGhostButton(JButton btn) {
        btn.setBackground(bgSurface());
        btn.setForeground(textPrimary());
        btn.setOpaque(true);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderSubtle(), 1),
                new EmptyBorder(6, 12, 6, 12)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}