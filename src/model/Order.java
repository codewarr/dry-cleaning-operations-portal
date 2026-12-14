package model;

import store.OrderStage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String orderNumber;
    private final String phoneLast4;
    private final LocalDate receivedDate;
    private OrderStage stage;
    private boolean receiptUploaded;
    private String receiptInfo;
    private String receiptFilePath;
    private final List<Inspection> inspections = new ArrayList<>();
    private final List<ChatMessage> messages = new ArrayList<>();

    public Order(String orderNumber, String phoneLast4, LocalDate receivedDate, OrderStage stage,
                 boolean receiptUploaded, String receiptInfo) {
        this.orderNumber = orderNumber;
        this.phoneLast4 = phoneLast4;
        this.receivedDate = receivedDate != null ? receivedDate : LocalDate.now();
        this.stage = stage;
        this.receiptUploaded = receiptUploaded;
        this.receiptInfo = receiptInfo;
        this.receiptFilePath = "";
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getPhoneLast4() {
        return phoneLast4;
    }

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public OrderStage getStage() {
        return stage;
    }

    public void setStage(OrderStage stage) {
        this.stage = stage;
    }

    public boolean isReceiptUploaded() {
        return receiptUploaded;
    }

    public void setReceiptUploaded(boolean receiptUploaded) {
        this.receiptUploaded = receiptUploaded;
    }

    public String getReceiptInfo() {
        return receiptInfo;
    }

    public void setReceiptInfo(String receiptInfo) {
        this.receiptInfo = receiptInfo;
    }

    public String getReceiptFilePath() {
        return receiptFilePath;
    }

    public void setReceiptFilePath(String receiptFilePath) {
        this.receiptFilePath = receiptFilePath;
    }

    public List<Inspection> getInspections() {
        return inspections;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }
}