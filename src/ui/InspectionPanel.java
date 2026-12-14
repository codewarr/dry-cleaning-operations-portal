package ui;

import model.Inspection;
import model.Order;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.List;

public class InspectionPanel extends JPanel {
    private List<Inspection> inspections;
    private int currentIndex = 0;

    private final JPanel photoBox;
    private final JLabel photoLabel;
    private final JTextArea noteArea;
    private final JLabel pageLabel;
    private final JButton prevBtn;
    private final JButton nextBtn;

    public InspectionPanel() {
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        photoBox = new JPanel(new BorderLayout());
        photoBox.setPreferredSize(new Dimension(0, 250));

        photoLabel = new JLabel("", SwingConstants.CENTER);
        photoLabel.setFont(ThemeConfig.font(Font.BOLD, 14));
        photoBox.add(photoLabel, BorderLayout.CENTER);

        noteArea = new JTextArea(4, 20);
        noteArea.setEditable(false);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        noteArea.setFont(ThemeConfig.font(Font.PLAIN, 13));
        noteArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(photoBox, BorderLayout.CENTER);
        centerPanel.add(noteArea, BorderLayout.SOUTH);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        navPanel.setOpaque(false);

        prevBtn = new JButton("Prev");
        prevBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        pageLabel = new JLabel("0 / 0");
        pageLabel.setFont(ThemeConfig.font(Font.BOLD, 12));
        nextBtn = new JButton("Next");
        nextBtn.setFont(ThemeConfig.font(Font.BOLD, 12));

        prevBtn.addActionListener(e -> {
            if (inspections != null && currentIndex > 0) {
                currentIndex--;
                renderCurrent();
            }
        });

        nextBtn.addActionListener(e -> {
            if (inspections != null && currentIndex < inspections.size() - 1) {
                currentIndex++;
                renderCurrent();
            }
        });

        navPanel.add(prevBtn);
        navPanel.add(pageLabel);
        navPanel.add(nextBtn);

        add(centerPanel, BorderLayout.CENTER);
        add(navPanel, BorderLayout.SOUTH);

        applyTheme();
    }

    public InspectionPanel(Order order) {
        this();
        loadOrder(order);
    }

    public void loadOrder(Order order) {
        this.inspections = order != null ? order.getInspections() : null;
        this.currentIndex = 0;
        renderCurrent();
    }

    private void renderCurrent() {
        if (inspections == null || inspections.isEmpty()) {
            photoLabel.setIcon(null);
            photoLabel.setText("No inspection records available");
            noteArea.setText("No pre-cleaning inspection notes were recorded for this order.");
            pageLabel.setText("0 / 0");
            prevBtn.setEnabled(false);
            nextBtn.setEnabled(false);
            return;
        }

        Inspection current = inspections.get(currentIndex);
        String imgPath = current.getImagePath();
        if (imgPath != null && !imgPath.isEmpty() && new File(imgPath).exists()) {
            ImageIcon raw = new ImageIcon(imgPath);
            if (raw.getIconWidth() > 0) {
                Image scaled = raw.getImage().getScaledInstance(320, 210, Image.SCALE_SMOOTH);
                photoLabel.setIcon(new ImageIcon(scaled));
                photoLabel.setText("");
            } else {
                photoLabel.setIcon(null);
                photoLabel.setText(current.getPhotoLabel());
            }
        } else {
            photoLabel.setIcon(null);
            photoLabel.setText(current.getPhotoLabel());
        }

        noteArea.setText(current.getNote());
        pageLabel.setText((currentIndex + 1) + " / " + inspections.size());

        prevBtn.setEnabled(currentIndex > 0);
        nextBtn.setEnabled(currentIndex < inspections.size() - 1);
    }

    public void applyTheme() {
        setBackground(ThemeConfig.bgPrimary());

        photoBox.setBackground(ThemeConfig.bgHeader());
        photoBox.setBorder(BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1));
        photoLabel.setForeground(ThemeConfig.textSecondary());

        noteArea.setBackground(ThemeConfig.bgHeader());
        noteArea.setForeground(ThemeConfig.textPrimary());

        pageLabel.setForeground(ThemeConfig.textPrimary());
        ThemeConfig.styleBlueButton(prevBtn);
        ThemeConfig.styleBlueButton(nextBtn);

        repaint();
    }
}