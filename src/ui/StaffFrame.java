package ui;

import model.ChatMessage;
import model.Inspection;
import model.Order;
import store.OrderStage;
import store.OrderStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class StaffFrame extends JPanel {
    private final OrderStore store;
    private final Runnable onExitToLogin;

    private final CardLayout modeLayout = new CardLayout();
    private final JPanel modeContainer = new JPanel(modeLayout);

    private final JPanel topBar;
    private final JLabel titleLabel;
    private final JButton batchTabBtn;
    private final JButton calendarTabBtn;
    private final JButton exitBtn;

    // Batch registration components
    private final JPanel batchPanel;
    private final DefaultTableModel batchTableModel;
    private final JTable batchTable;
    private final JTextField batchOrderField;
    private final JTextField batchPhoneField;
    private final JTextField batchDateField;
    private final JComboBox<OrderStage> batchStageCombo = new JComboBox<>(OrderStage.values());
    private final JTextField batchNoteField;
    private final JButton addRowBtn;
    private final JButton removeRowBtn;
    private final JButton saveBatchBtn;

    // Calendar & order management components
    private final JPanel calendarViewPanel;
    private YearMonth currentMonth = YearMonth.now();
    private LocalDate selectedDate = LocalDate.now();
    private final JLabel monthLabel;
    private final JPanel calendarGridPanel;
    private final JLabel selectedDateLabel;
    private final JPanel dateOrdersListPanel;
    private final JComboBox<OrderStage> bulkStageCombo = new JComboBox<>(OrderStage.values());
    private final JButton applyBulkStageBtn;

    private final List<OrderCheckRow> currentDayRows = new ArrayList<>();
    private Order activeDetailOrder;
    private String pendingReceiptFilePath = "";
    private String pendingInspectionImagePath = "";

    private final JPanel detailPanel;
    private final JLabel detailHeaderLabel;
    private final JComboBox<OrderStage> detailStageCombo = new JComboBox<>(OrderStage.values());
    private final JCheckBox receiptUploadedCheck;
    private final JButton uploadReceiptBtn;
    private final JLabel receiptFileLabel;
    private final JTextArea receiptTextArea;
    private final JButton uploadInspectionPhotoBtn;
    private final JLabel inspectionFileLabel;
    private final JTextField inspectionNoteField;
    private final JTextArea qnaHistoryArea;
    private final JTextField staffReplyField;
    private final JButton sendReplyBtn;
    private final JButton saveOrderChangesBtn;

    private static class OrderCheckRow {
        final Order order;
        final JCheckBox checkBox;
        final JComboBox<OrderStage> stageBox;

        OrderCheckRow(Order order, JCheckBox checkBox, JComboBox<OrderStage> stageBox) {
            this.order = order;
            this.checkBox = checkBox;
            this.stageBox = stageBox;
        }
    }

    public StaffFrame(OrderStore store, Runnable onExitToLogin) {
        this.store = store;
        this.onExitToLogin = onExitToLogin;
        setLayout(new BorderLayout());

        // Top navigation bar
        topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBorder(new EmptyBorder(12, 16, 12, 16));

        titleLabel = new JLabel("Staff Operations");
        titleLabel.setFont(ThemeConfig.font(Font.BOLD, 16));

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navButtons.setOpaque(false);

        batchTabBtn = new JButton("Batch Intake");
        batchTabBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        calendarTabBtn = new JButton("Calendar & Orders");
        calendarTabBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        exitBtn = new JButton("Exit");
        exitBtn.setFont(ThemeConfig.font(Font.BOLD, 12));

        batchTabBtn.addActionListener(e -> modeLayout.show(modeContainer, "BATCH"));
        calendarTabBtn.addActionListener(e -> {
            refreshCalendarAndOrders();
            modeLayout.show(modeContainer, "CALENDAR");
        });
        exitBtn.addActionListener(e -> {
            if (onExitToLogin != null) {
                onExitToLogin.run();
            }
        });

        navButtons.add(batchTabBtn);
        navButtons.add(calendarTabBtn);
        navButtons.add(exitBtn);

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(navButtons, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // --- 1. Batch Intake Panel ---
        batchPanel = new JPanel(new BorderLayout(0, 14));
        batchPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        String[] columns = {"Order #", "Phone Last 4", "Date (YYYY-MM-DD)", "Stage", "Initial Inspection Note"};
        batchTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column != 3;
            }
        };
        batchTable = new JTable(batchTableModel);
        batchTable.setRowHeight(28);
        batchTable.setFont(ThemeConfig.font(Font.PLAIN, 13));
        batchTable.getTableHeader().setFont(ThemeConfig.font(Font.BOLD, 12));

        JScrollPane batchScroll = new JScrollPane(batchTable);

        JPanel quickEntryCard = new JPanel(new GridBagLayout());
        quickEntryCard.setBorder(new EmptyBorder(14, 14, 14, 14));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        batchOrderField = new JTextField(8);
        batchPhoneField = new JTextField(6);
        batchDateField = new JTextField(LocalDate.now().toString(), 10);
        batchStageCombo.setFont(ThemeConfig.font(Font.PLAIN, 12));
        batchNoteField = new JTextField(18);

        addRowBtn = new JButton("Add Row");
        addRowBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        removeRowBtn = new JButton("Remove Row");
        removeRowBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        saveBatchBtn = new JButton("Create All Orders");
        saveBatchBtn.setFont(ThemeConfig.font(Font.BOLD, 13));

        gbc.gridy = 0;
        gbc.gridx = 0; quickEntryCard.add(makeFieldLabel("Order #"), gbc);
        gbc.gridx = 1; quickEntryCard.add(makeFieldLabel("Last 4"), gbc);
        gbc.gridx = 2; quickEntryCard.add(makeFieldLabel("Date"), gbc);
        gbc.gridx = 3; quickEntryCard.add(makeFieldLabel("Stage"), gbc);
        gbc.gridx = 4; quickEntryCard.add(makeFieldLabel("Inspection Note"), gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; quickEntryCard.add(batchOrderField, gbc);
        gbc.gridx = 1; quickEntryCard.add(batchPhoneField, gbc);
        gbc.gridx = 2; quickEntryCard.add(batchDateField, gbc);
        gbc.gridx = 3; quickEntryCard.add(batchStageCombo, gbc);
        gbc.gridx = 4; quickEntryCard.add(batchNoteField, gbc);

        JPanel batchActionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        batchActionBar.setOpaque(false);
        batchActionBar.add(addRowBtn);
        batchActionBar.add(removeRowBtn);
        batchActionBar.add(saveBatchBtn);

        JPanel batchBottom = new JPanel(new BorderLayout());
        batchBottom.setOpaque(false);
        batchBottom.add(quickEntryCard, BorderLayout.CENTER);
        batchBottom.add(batchActionBar, BorderLayout.SOUTH);

        batchPanel.add(batchScroll, BorderLayout.CENTER);
        batchPanel.add(batchBottom, BorderLayout.SOUTH);

        addRowBtn.addActionListener(e -> {
            String orderNo = batchOrderField.getText().trim();
            String phone4 = batchPhoneField.getText().trim();
            String dateStr = batchDateField.getText().trim().isEmpty() ? LocalDate.now().toString() : batchDateField.getText().trim();
            OrderStage st = (OrderStage) batchStageCombo.getSelectedItem();
            String note = batchNoteField.getText().trim();

            if (orderNo.isEmpty() || phone4.length() != 4) {
                JOptionPane.showMessageDialog(
                        this,
                        "Enter a valid Order Number and a 4-digit phone suffix.",
                        "Invalid Row",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            batchTableModel.addRow(new Object[]{orderNo, phone4, dateStr, st, note});
            batchOrderField.setText("");
            batchPhoneField.setText("");
            batchNoteField.setText("");
            batchOrderField.requestFocusInWindow();
        });

        removeRowBtn.addActionListener(e -> {
            int row = batchTable.getSelectedRow();
            if (row >= 0) {
                batchTableModel.removeRow(row);
            }
        });

        saveBatchBtn.addActionListener(e -> {
            if (batchTable.isEditing()) {
                batchTable.getCellEditor().stopCellEditing();
            }
            List<Order> createdList = new ArrayList<>();
            for (int r = 0; r < batchTableModel.getRowCount(); r++) {
                String orderNo = String.valueOf(batchTableModel.getValueAt(r, 0)).trim();
                String phone4 = String.valueOf(batchTableModel.getValueAt(r, 1)).trim();
                String dateStr = String.valueOf(batchTableModel.getValueAt(r, 2)).trim();
                Object stageObj = batchTableModel.getValueAt(r, 3);
                String note = String.valueOf(batchTableModel.getValueAt(r, 4)).trim();

                LocalDate parsedDate;
                try {
                    parsedDate = LocalDate.parse(dateStr);
                } catch (Exception ex) {
                    parsedDate = LocalDate.now();
                }

                OrderStage st = (stageObj instanceof OrderStage) ? (OrderStage) stageObj : OrderStage.JUST_RECEIVED;
                Order order = new Order(orderNo, phone4, parsedDate, st, false, "");
                if (!note.isEmpty()) {
                    order.getInspections().add(new Inspection("[Photo 1: Intake Check]", note));
                }
                createdList.add(order);
            }

            int count = store.addBatchOrders(createdList);
            if (count > 0) {
                batchTableModel.setRowCount(0);
                JOptionPane.showMessageDialog(
                        this,
                        count + " order(s) created successfully.",
                        "Batch Created",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Add at least one valid row before creating orders.",
                        "Nothing Created",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        // --- 2. Calendar & Order Management Panel ---
        calendarViewPanel = new JPanel(new BorderLayout(16, 0));
        calendarViewPanel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel leftCol = new JPanel(new BorderLayout(0, 12));
        leftCol.setPreferredSize(new Dimension(450, 0));

        JPanel calBox = new JPanel(new BorderLayout(0, 8));
        calBox.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel calHeader = new JPanel(new BorderLayout());
        calHeader.setOpaque(false);
        JButton prevMonthBtn = new JButton("<");
        prevMonthBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        JButton nextMonthBtn = new JButton(">");
        nextMonthBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(ThemeConfig.font(Font.BOLD, 14));

        prevMonthBtn.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            renderCalendarGrid();
        });
        nextMonthBtn.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            renderCalendarGrid();
        });

        calHeader.add(prevMonthBtn, BorderLayout.WEST);
        calHeader.add(monthLabel, BorderLayout.CENTER);
        calHeader.add(nextMonthBtn, BorderLayout.EAST);

        calendarGridPanel = new JPanel(new GridLayout(0, 7, 4, 4));
        calendarGridPanel.setOpaque(false);

        calBox.add(calHeader, BorderLayout.NORTH);
        calBox.add(calendarGridPanel, BorderLayout.CENTER);

        JPanel dayOrdersCard = new JPanel(new BorderLayout(0, 8));
        dayOrdersCard.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel dayTop = new JPanel(new BorderLayout());
        dayTop.setOpaque(false);
        selectedDateLabel = new JLabel();
        selectedDateLabel.setFont(ThemeConfig.font(Font.BOLD, 13));

        JPanel bulkBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        bulkBar.setOpaque(false);
        bulkStageCombo.setFont(ThemeConfig.font(Font.PLAIN, 12));
        applyBulkStageBtn = new JButton("Bulk Update");
        applyBulkStageBtn.setFont(ThemeConfig.font(Font.BOLD, 11));
        applyBulkStageBtn.addActionListener(e -> {
            OrderStage targetStage = (OrderStage) bulkStageCombo.getSelectedItem();
            List<Order> checkedOrders = new ArrayList<>();
            for (OrderCheckRow row : currentDayRows) {
                if (row.checkBox.isSelected()) {
                    checkedOrders.add(row.order);
                }
            }
            if (checkedOrders.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Select at least one order checkbox for bulk update.",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            store.bulkUpdateStage(checkedOrders, targetStage);
            refreshDayOrdersList();
            if (activeDetailOrder != null && checkedOrders.contains(activeDetailOrder)) {
                detailStageCombo.setSelectedItem(targetStage);
            }
        });

        bulkBar.add(bulkStageCombo);
        bulkBar.add(applyBulkStageBtn);

        dayTop.add(selectedDateLabel, BorderLayout.WEST);
        dayTop.add(bulkBar, BorderLayout.EAST);

        dateOrdersListPanel = new JPanel();
        dateOrdersListPanel.setLayout(new BoxLayout(dateOrdersListPanel, BoxLayout.Y_AXIS));
        dateOrdersListPanel.setOpaque(false);

        JScrollPane dayScroll = new JScrollPane(dateOrdersListPanel);
        dayScroll.setPreferredSize(new Dimension(0, 190));

        dayOrdersCard.add(dayTop, BorderLayout.NORTH);
        dayOrdersCard.add(dayScroll, BorderLayout.CENTER);

        leftCol.add(calBox, BorderLayout.NORTH);
        leftCol.add(dayOrdersCard, BorderLayout.CENTER);

        // Right: Individual Order Detail Editor (Stage, Receipt Upload, Inspection Photo Upload, Q&A Reply)
        detailPanel = new JPanel();
        detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
        detailPanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        detailHeaderLabel = new JLabel("Select an order to manage details");
        detailHeaderLabel.setFont(ThemeConfig.font(Font.BOLD, 15));
        detailHeaderLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailStageCombo.setFont(ThemeConfig.font(Font.PLAIN, 13));
        detailStageCombo.setMaximumSize(new Dimension(260, 32));
        detailStageCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        receiptUploadedCheck = new JCheckBox("Receipt Ready / Uploaded");
        receiptUploadedCheck.setFont(ThemeConfig.font(Font.BOLD, 12));
        receiptUploadedCheck.setOpaque(false);
        receiptUploadedCheck.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel receiptUploadRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        receiptUploadRow.setOpaque(false);
        receiptUploadRow.setMaximumSize(new Dimension(520, 34));
        receiptUploadRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        uploadReceiptBtn = new JButton("Upload Receipt File...");
        uploadReceiptBtn.setFont(ThemeConfig.font(Font.BOLD, 11));
        receiptFileLabel = new JLabel("No receipt file selected");
        receiptFileLabel.setFont(ThemeConfig.font(Font.PLAIN, 11));
        receiptFileLabel.setForeground(ThemeConfig.textSecondary());

        uploadReceiptBtn.addActionListener(e -> {
            if (activeDetailOrder == null) {
                JOptionPane.showMessageDialog(this, "Select an order first.", "No Order", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Receipt File (Image, PDF, or Text)");
            chooser.setFileFilter(new FileNameExtensionFilter("Receipt Files (JPG, PNG, PDF, TXT)", "jpg", "jpeg", "png", "pdf", "txt"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selected = chooser.getSelectedFile();
                pendingReceiptFilePath = selected.getAbsolutePath();
                receiptFileLabel.setText(selected.getName());
                receiptUploadedCheck.setSelected(true);
            }
        });

        receiptUploadRow.add(uploadReceiptBtn);
        receiptUploadRow.add(receiptFileLabel);

        receiptTextArea = new JTextArea(3, 24);
        receiptTextArea.setFont(ThemeConfig.font(Font.PLAIN, 12));
        receiptTextArea.setLineWrap(true);
        receiptTextArea.setWrapStyleWord(true);
        JScrollPane receiptScroll = new JScrollPane(receiptTextArea);
        receiptScroll.setMaximumSize(new Dimension(520, 72));
        receiptScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel inspectionUploadRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        inspectionUploadRow.setOpaque(false);
        inspectionUploadRow.setMaximumSize(new Dimension(520, 34));
        inspectionUploadRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        uploadInspectionPhotoBtn = new JButton("Upload Inspection Photo...");
        uploadInspectionPhotoBtn.setFont(ThemeConfig.font(Font.BOLD, 11));
        inspectionFileLabel = new JLabel("No photo selected");
        inspectionFileLabel.setFont(ThemeConfig.font(Font.PLAIN, 11));
        inspectionFileLabel.setForeground(ThemeConfig.textSecondary());

        uploadInspectionPhotoBtn.addActionListener(e -> {
            if (activeDetailOrder == null) {
                JOptionPane.showMessageDialog(this, "Select an order first.", "No Order", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Inspection Photo");
            chooser.setFileFilter(new FileNameExtensionFilter("Image Files (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selected = chooser.getSelectedFile();
                pendingInspectionImagePath = selected.getAbsolutePath();
                inspectionFileLabel.setText(selected.getName());
            }
        });

        inspectionUploadRow.add(uploadInspectionPhotoBtn);
        inspectionUploadRow.add(inspectionFileLabel);

        inspectionNoteField = new JTextField();
        inspectionNoteField.setFont(ThemeConfig.font(Font.PLAIN, 12));
        inspectionNoteField.setMaximumSize(new Dimension(520, 30));
        inspectionNoteField.setAlignmentX(Component.LEFT_ALIGNMENT);

        saveOrderChangesBtn = new JButton("Save Order Updates");
        saveOrderChangesBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
        saveOrderChangesBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveOrderChangesBtn.addActionListener(e -> {
            if (activeDetailOrder == null) {
                return;
            }
            OrderStage st = (OrderStage) detailStageCombo.getSelectedItem();
            store.updateStage(activeDetailOrder, st);
            store.updateReceipt(
                    activeDetailOrder,
                    receiptUploadedCheck.isSelected(),
                    receiptTextArea.getText(),
                    pendingReceiptFilePath
            );

            String noteTxt = inspectionNoteField.getText().trim();
            if (!pendingInspectionImagePath.isEmpty() || !noteTxt.isEmpty()) {
                String fileName = !pendingInspectionImagePath.isEmpty()
                        ? new File(pendingInspectionImagePath).getName()
                        : "Inspection #" + (activeDetailOrder.getInspections().size() + 1);
                store.addInspection(
                        activeDetailOrder,
                        fileName,
                        noteTxt.isEmpty() ? "Inspection photo uploaded." : noteTxt,
                        pendingInspectionImagePath
                );
                pendingInspectionImagePath = "";
                inspectionFileLabel.setText("No photo selected");
                inspectionNoteField.setText("");
            }
            refreshDayOrdersList();
            renderQnaHistory();
            JOptionPane.showMessageDialog(
                    this,
                    "Order #" + activeDetailOrder.getOrderNumber() + " updated.",
                    "Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        qnaHistoryArea = new JTextArea(4, 24);
        qnaHistoryArea.setEditable(false);
        qnaHistoryArea.setFont(ThemeConfig.font(Font.PLAIN, 12));
        qnaHistoryArea.setLineWrap(true);
        qnaHistoryArea.setWrapStyleWord(true);
        JScrollPane qnaScroll = new JScrollPane(qnaHistoryArea);
        qnaScroll.setMaximumSize(new Dimension(520, 80));
        qnaScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel replyRow = new JPanel(new BorderLayout(6, 0));
        replyRow.setOpaque(false);
        replyRow.setMaximumSize(new Dimension(520, 34));
        replyRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        staffReplyField = new JTextField();
        staffReplyField.setFont(ThemeConfig.font(Font.PLAIN, 12));
        sendReplyBtn = new JButton("Reply & SMS");
        sendReplyBtn.setFont(ThemeConfig.font(Font.BOLD, 11));
        sendReplyBtn.addActionListener(e -> {
            if (activeDetailOrder == null) {
                return;
            }
            String reply = staffReplyField.getText().trim();
            if (!reply.isEmpty()) {
                store.addStaffReply(activeDetailOrder, reply);
                staffReplyField.setText("");
                renderQnaHistory();
            }
        });
        replyRow.add(staffReplyField, BorderLayout.CENTER);
        replyRow.add(sendReplyBtn, BorderLayout.EAST);

        detailPanel.add(detailHeaderLabel);
        detailPanel.add(Box.createVerticalStrut(8));
        detailPanel.add(makeFieldLabel("Individual Stage"));
        detailPanel.add(Box.createVerticalStrut(4));
        detailPanel.add(detailStageCombo);
        detailPanel.add(Box.createVerticalStrut(8));
        detailPanel.add(receiptUploadedCheck);
        detailPanel.add(Box.createVerticalStrut(4));
        detailPanel.add(receiptUploadRow);
        detailPanel.add(Box.createVerticalStrut(4));
        detailPanel.add(receiptScroll);
        detailPanel.add(Box.createVerticalStrut(8));
        detailPanel.add(makeFieldLabel("Inspection Photo & Note"));
        detailPanel.add(Box.createVerticalStrut(4));
        detailPanel.add(inspectionUploadRow);
        detailPanel.add(Box.createVerticalStrut(4));
        detailPanel.add(inspectionNoteField);
        detailPanel.add(Box.createVerticalStrut(8));
        detailPanel.add(saveOrderChangesBtn);
        detailPanel.add(Box.createVerticalStrut(10));
        detailPanel.add(makeFieldLabel("Customer Q&A"));
        detailPanel.add(Box.createVerticalStrut(4));
        detailPanel.add(qnaScroll);
        detailPanel.add(Box.createVerticalStrut(6));
        detailPanel.add(replyRow);

        JScrollPane detailScroll = new JScrollPane(detailPanel);
        detailScroll.setBorder(null);

        calendarViewPanel.add(leftCol, BorderLayout.WEST);
        calendarViewPanel.add(detailScroll, BorderLayout.CENTER);

        modeContainer.add(batchPanel, "BATCH");
        modeContainer.add(calendarViewPanel, "CALENDAR");
        add(modeContainer, BorderLayout.CENTER);

        refreshCalendarAndOrders();
        applyTheme();
    }

    private JLabel makeFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemeConfig.font(Font.BOLD, 11));
        lbl.setForeground(ThemeConfig.textSecondary());
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    public void refreshCalendarAndOrders() {
        renderCalendarGrid();
        refreshDayOrdersList();
    }

    private void renderCalendarGrid() {
        calendarGridPanel.removeAll();
        monthLabel.setText(currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));

        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        for (String d : days) {
            JLabel hdr = new JLabel(d, SwingConstants.CENTER);
            hdr.setFont(ThemeConfig.font(Font.BOLD, 11));
            hdr.setForeground(ThemeConfig.textSecondary());
            calendarGridPanel.add(hdr);
        }

        LocalDate firstOfMonth = currentMonth.atDay(1);
        DayOfWeek firstDow = firstOfMonth.getDayOfWeek();
        int leadingBlanks = firstDow.getValue() - 1;
        for (int i = 0; i < leadingBlanks; i++) {
            calendarGridPanel.add(new JLabel(""));
        }

        int lengthOfMonth = currentMonth.lengthOfMonth();
        for (int day = 1; day <= lengthOfMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            int count = store.findByDate(date).size();
            String labelText = count > 0 ? day + " (" + count + ")" : String.valueOf(day);

            JButton dayBtn = new JButton(labelText);
            dayBtn.setFont(ThemeConfig.font(date.equals(selectedDate) ? Font.BOLD : Font.PLAIN, 11));
            if (date.equals(selectedDate)) {
                ThemeConfig.styleBlueButton(dayBtn);
            } else {
                ThemeConfig.styleGhostButton(dayBtn);
            }
            dayBtn.addActionListener(e -> {
                selectedDate = date;
                refreshCalendarAndOrders();
            });
            calendarGridPanel.add(dayBtn);
        }

        calendarGridPanel.revalidate();
        calendarGridPanel.repaint();
    }

    private void refreshDayOrdersList() {
        dateOrdersListPanel.removeAll();
        currentDayRows.clear();

        selectedDateLabel.setText("Orders on " + selectedDate);
        List<Order> dayOrders = store.findByDate(selectedDate);

        if (dayOrders.isEmpty()) {
            JLabel empty = new JLabel("No orders on this date.");
            empty.setFont(ThemeConfig.font(Font.PLAIN, 12));
            empty.setForeground(ThemeConfig.textSecondary());
            empty.setBorder(new EmptyBorder(10, 8, 10, 8));
            dateOrdersListPanel.add(empty);
        } else {
            for (Order o : dayOrders) {
                JPanel itemRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
                itemRow.setOpaque(false);
                itemRow.setMaximumSize(new Dimension(420, 38));

                JCheckBox chk = new JCheckBox();
                chk.setOpaque(false);

                JButton openBtn = new JButton("#" + o.getOrderNumber() + " (" + o.getPhoneLast4() + ")");
                openBtn.setFont(ThemeConfig.font(Font.BOLD, 12));
                ThemeConfig.styleGhostButton(openBtn);
                openBtn.addActionListener(e -> loadOrderDetail(o));

                JComboBox<OrderStage> rowStage = new JComboBox<>(OrderStage.values());
                rowStage.setSelectedItem(o.getStage());
                rowStage.setFont(ThemeConfig.font(Font.PLAIN, 11));
                rowStage.addActionListener(e -> {
                    OrderStage chosen = (OrderStage) rowStage.getSelectedItem();
                    store.updateStage(o, chosen);
                    if (activeDetailOrder == o) {
                        detailStageCombo.setSelectedItem(chosen);
                    }
                });

                itemRow.add(chk);
                itemRow.add(openBtn);
                itemRow.add(rowStage);
                dateOrdersListPanel.add(itemRow);

                currentDayRows.add(new OrderCheckRow(o, chk, rowStage));
            }
        }

        dateOrdersListPanel.revalidate();
        dateOrdersListPanel.repaint();
    }

    private void loadOrderDetail(Order order) {
        this.activeDetailOrder = order;
        detailHeaderLabel.setText("Order #" + order.getOrderNumber() + "  |  Date: " + order.getReceivedDate());
        detailStageCombo.setSelectedItem(order.getStage());
        receiptUploadedCheck.setSelected(order.isReceiptUploaded());
        receiptTextArea.setText(order.getReceiptInfo() != null ? order.getReceiptInfo() : "");

        pendingReceiptFilePath = order.getReceiptFilePath() != null ? order.getReceiptFilePath() : "";
        if (!pendingReceiptFilePath.isEmpty()) {
            receiptFileLabel.setText(new File(pendingReceiptFilePath).getName());
        } else {
            receiptFileLabel.setText("No receipt file selected");
        }

        pendingInspectionImagePath = "";
        inspectionFileLabel.setText("No photo selected");
        inspectionNoteField.setText("");

        renderQnaHistory();
    }

    private void renderQnaHistory() {
        if (activeDetailOrder == null) {
            qnaHistoryArea.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (ChatMessage m : activeDetailOrder.getMessages()) {
            sb.append(m.isCustomer() ? "Customer: " : "Staff: ").append(m.getText()).append("\n");
        }
        qnaHistoryArea.setText(sb.toString());
    }

    public void applyTheme() {
        Color bg = ThemeConfig.bgPrimary();
        Color fg = ThemeConfig.textPrimary();

        setBackground(bg);
        topBar.setBackground(ThemeConfig.bgHeader());
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeConfig.borderSubtle()),
                new EmptyBorder(12, 16, 12, 16)
        ));
        titleLabel.setForeground(fg);

        ThemeConfig.styleBlueButton(batchTabBtn);
        ThemeConfig.styleBlueButton(calendarTabBtn);
        ThemeConfig.styleBlueButton(exitBtn);

        batchPanel.setBackground(bg);
        calendarViewPanel.setBackground(bg);
        detailPanel.setBackground(ThemeConfig.bgHeader());
        detailPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1),
                new EmptyBorder(14, 16, 14, 16)
        ));
        detailHeaderLabel.setForeground(fg);
        receiptUploadedCheck.setForeground(fg);

        ThemeConfig.styleBlueButton(addRowBtn);
        ThemeConfig.styleGhostButton(removeRowBtn);
        ThemeConfig.styleBlueButton(saveBatchBtn);
        ThemeConfig.styleBlueButton(applyBulkStageBtn);
        ThemeConfig.styleBlueButton(uploadReceiptBtn);
        ThemeConfig.styleBlueButton(uploadInspectionPhotoBtn);
        ThemeConfig.styleBlueButton(saveOrderChangesBtn);
        ThemeConfig.styleBlueButton(sendReplyBtn);

        batchTable.setBackground(ThemeConfig.bgSurface());
        batchTable.setForeground(fg);
        batchTable.setGridColor(ThemeConfig.borderSubtle());

        receiptTextArea.setBackground(ThemeConfig.bgSurface());
        receiptTextArea.setForeground(fg);
        qnaHistoryArea.setBackground(ThemeConfig.bgSurface());
        qnaHistoryArea.setForeground(fg);

        styleTextField(batchOrderField, fg);
        styleTextField(batchPhoneField, fg);
        styleTextField(batchDateField, fg);
        styleTextField(batchNoteField, fg);
        styleTextField(inspectionNoteField, fg);
        styleTextField(staffReplyField, fg);

        renderCalendarGrid();
        refreshDayOrdersList();

        revalidate();
        repaint();
    }

    private void styleTextField(JTextField field, Color fg) {
        field.setBackground(ThemeConfig.bgSurface());
        field.setForeground(fg);
        field.setCaretColor(fg);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConfig.borderSubtle(), 1),
                new EmptyBorder(4, 8, 4, 8)
        ));
    }
}