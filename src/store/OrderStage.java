package store;

public enum OrderStage {
    JUST_RECEIVED("Just received", "📥"),
    BEING_INSPECTED("Being inspected", "🔍"),
    CLEANING("Cleaning", "🫧"),
    READY_FOR_PICKUP("Ready for pickup", "✅");

    private final String label;
    private final String activeIcon;

    OrderStage(String label, String activeIcon) {
        this.label = label;
        this.activeIcon = activeIcon;
    }

    public String getLabel() {
        return label;
    }

    public String getActiveIcon() {
        return activeIcon;
    }
}