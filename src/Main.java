import model.ChatMessage;
import model.Inspection;
import model.Order;
import store.OrderStage;
import store.OrderStore;
import ui.LoginPanel;
import ui.MainCustomerFrame;
import ui.StaffFrame;
import ui.StaffLoginDialog;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class Main {
    private static final OrderStore orderStore = new OrderStore();
    private static final String STAFF_ID = "staff";
    private static final String STAFF_PASSWORD = "1234";

    public static void main(String[] args) {
        seedOrders();

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Dry Cleaning Operations & Customer Portal");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(960, 720);
            frame.setMinimumSize(new Dimension(500, 660));
            frame.setLocationRelativeTo(null);

            CardLayout rootLayout = new CardLayout();
            JPanel rootPanel = new JPanel(rootLayout);

            MainCustomerFrame mainCustomerFrame = new MainCustomerFrame(() -> rootLayout.show(rootPanel, "LOGIN"));
            StaffFrame staffFrame = new StaffFrame(orderStore, () -> rootLayout.show(rootPanel, "LOGIN"));

            LoginPanel loginPanel = new LoginPanel(
                    orderStore,
                    selectedOrder -> {
                        mainCustomerFrame.loadOrder(selectedOrder);
                        rootLayout.show(rootPanel, "CUSTOMER");
                    },
                    () -> {
                        StaffLoginDialog dialog = new StaffLoginDialog(frame, STAFF_ID, STAFF_PASSWORD);
                        dialog.setVisible(true);
                        if (dialog.isAuthenticated()) {
                            staffFrame.refreshCalendarAndOrders();
                            rootLayout.show(rootPanel, "STAFF");
                        }
                    },
                    () -> {
                        mainCustomerFrame.applyTheme();
                        staffFrame.applyTheme();
                    }
            );

            rootPanel.add(loginPanel, "LOGIN");
            rootPanel.add(mainCustomerFrame, "CUSTOMER");
            rootPanel.add(staffFrame, "STAFF");

            frame.setContentPane(rootPanel);
            frame.setVisible(true);
        });
    }

    private static void seedOrders() {
        LocalDate today = LocalDate.now();

        Order o1 = new Order("1001", "1234", today, OrderStage.CLEANING, false, "");
        o1.getInspections().add(new Inspection("[Photo 1: Shirt Collar]", "Light discoloration detected along the inner collar. Spot treatment in progress."));
        o1.getInspections().add(new Inspection("[Photo 2: Left Cuff Button]", "Thread is slightly loose. Will reinforce after cleaning."));
        o1.getMessages().add(new ChatMessage(true, "Hi, will my order be ready for pickup before 5:00 PM on Friday?"));
        o1.getMessages().add(new ChatMessage(false, "Yes, it is scheduled to finish Thursday afternoon, so you can pick it up anytime Friday."));
        orderStore.addOrder(o1);

        Order o2 = new Order(
                "1002",
                "5678",
                today,
                OrderStage.READY_FOR_PICKUP,
                true,
                "FINAL RECEIPT\n" +
                        "----------------------------------------\n" +
                        "1x Men's Two-Piece Suit\n" +
                        "2x Dress Shirts\n" +
                        "Spot Treatment Upcharge: Included\n" +
                        "----------------------------------------\n" +
                        "Total: $24.50 (Paid)"
        );
        o2.getInspections().add(new Inspection("[Photo 1: Jacket Front]", "No issues found during pre-cleaning inspection."));
        o2.getMessages().add(new ChatMessage(false, "Your order is complete and ready for pickup."));
        orderStore.addOrder(o2);
    }
}