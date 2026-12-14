package store;

import model.ChatMessage;
import model.Inspection;
import model.Order;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrderStore {
    private final List<Order> orders = new ArrayList<>();

    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(orders);
    }

    public void addOrder(Order order) {
        if (order != null) {
            orders.add(order);
        }
    }

    public int addBatchOrders(List<Order> batch) {
        int added = 0;
        for (Order o : batch) {
            if (o != null && !o.getOrderNumber().isBlank() && o.getPhoneLast4().length() == 4) {
                orders.add(o);
                added++;
            }
        }
        return added;
    }

    public Order findByOrderAndPhone(String orderNumber, String phoneLast4) {
        for (Order o : orders) {
            if (o.getOrderNumber().equalsIgnoreCase(orderNumber) && o.getPhoneLast4().equals(phoneLast4)) {
                return o;
            }
        }
        return null;
    }

    public List<Order> findByDate(LocalDate date) {
        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (o.getReceivedDate().equals(date)) {
                result.add(o);
            }
        }
        return result;
    }

    public void updateStage(Order order, OrderStage nextStage) {
        if (order != null && nextStage != null) {
            order.setStage(nextStage);
        }
    }

    public void bulkUpdateStage(List<Order> targets, OrderStage nextStage) {
        if (targets == null || nextStage == null) {
            return;
        }
        for (Order o : targets) {
            o.setStage(nextStage);
        }
    }

    public void addInspection(Order order, String photoLabel, String note) {
        addInspection(order, photoLabel, note, "");
    }

    public void addInspection(Order order, String photoLabel, String note, String imagePath) {
        if (order != null) {
            order.getInspections().add(new Inspection(photoLabel, note, imagePath));
        }
    }

    public void updateReceipt(Order order, boolean uploaded, String receiptText) {
        updateReceipt(order, uploaded, receiptText, order != null ? order.getReceiptFilePath() : "");
    }

    public void updateReceipt(Order order, boolean uploaded, String receiptText, String receiptFilePath) {
        if (order != null) {
            order.setReceiptUploaded(uploaded);
            order.setReceiptInfo(receiptText);
            order.setReceiptFilePath(receiptFilePath != null ? receiptFilePath : "");
        }
    }

    public void addStaffReply(Order order, String replyText) {
        if (order != null && replyText != null && !replyText.isBlank()) {
            order.getMessages().add(new ChatMessage(false, replyText.trim()));
            System.out.println("[SMS Alert Trigger] Order #" + order.getOrderNumber() + " - Staff reply sent: " + replyText.trim());
        }
    }
}