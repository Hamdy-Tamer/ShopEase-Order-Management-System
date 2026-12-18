package orders;


public enum OrderStatus {

    PENDING("Waiting for payment"),
    PAID("Paid, waiting to be shipped"),
    SHIPPED("On the way to the customer"),
    DELIVERED("Delivered to the customer"),
    CANCELLED("Cancelled");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    // Description for each status
    public String getLabel() {
        return label;
    }

    // Tells whether an order in this status may move to the given status.

    public boolean canMoveTo(OrderStatus next) {
        if (next == null) {
            return false;
        }
        switch (this) {
            case PENDING:
                return next == PAID || next == CANCELLED;
            case PAID:
                return next == SHIPPED || next == CANCELLED;
            case SHIPPED:
                return next == DELIVERED;
            case DELIVERED:
            case CANCELLED:
            default:
                return false;
        }
    }
}