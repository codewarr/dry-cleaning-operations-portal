package model;

public class ChatMessage {
    private final boolean customer;
    private final String text;

    public ChatMessage(boolean customer, String text) {
        this.customer = customer;
        this.text = text;
    }

    public boolean isCustomer() {
        return customer;
    }

    public String getText() {
        return text;
    }
}