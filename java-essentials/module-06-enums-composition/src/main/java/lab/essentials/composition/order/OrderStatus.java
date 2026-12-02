package lab.essentials.composition.order;

public enum OrderStatus {
    DRAFT("Draft"),
    SUBMITTED("Submitted"),
    SHIPPED("Shipped");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
