package orders;

import java.util.ArrayList;
import java.util.List;

import payments.PaymentMethod;
import products.Product;

/*
 holds items, calculates the total, accepts a payment
 and moves through its statuses while enforcing every business rule.
 */
public class Order {

    private final String orderId;
    private final String customerName;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.PENDING;
    private String paymentMethodName = "";
    private double paymentFee = 0;
    private double amountPaid = 0;


    public Order(String orderId, String customerName) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be empty.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.orderId = orderId;
        this.customerName = customerName.trim();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    // read only
    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }


    public OrderItem addItem(Product product, int quantity) {
        requirePending();
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        OrderItem.validateQuantityRange(quantity);

        OrderItem existing = findLine(product.getId());
        if (existing != null) {
            existing.increaseQuantity(quantity);
            return existing;
        }
        OrderItem line = new OrderItem(product, quantity);
        items.add(line);
        return line;
    }


    public void removeItem(String productId) {
        requirePending();
        OrderItem line = findLine(productId);
        if (line == null) {
            String shown = productId == null ? "" : productId.trim();
            throw new IllegalArgumentException(
                    "Product " + shown + " is not in order " + orderId + ".");
        }
        items.remove(line);
    }

    // Sum of all line totals
    public double calculateTotal() {
        double total = 0;
        for (OrderItem line : items) {
            total += line.getTotal();
        }
        return total;
    }


    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }
        requireCanMoveTo(OrderStatus.PAID);
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }

        double total = calculateTotal();
        double fee = method.calculateFee(total);
        double toPay = total + fee;

        if (!method.pay(toPay)) {
            return false;
        }
        paymentMethodName = method.getName();
        paymentFee = fee;
        amountPaid = toPay;
        status = OrderStatus.PAID;
        return true;
    }

    // PAID -> SHIPPED
    public void ship() {
        moveTo(OrderStatus.SHIPPED);
    }

    // SHIPPED -> DELIVERED
    public void deliver() {
        moveTo(OrderStatus.DELIVERED);
    }

    // Cancels the order (only from PENDING or PAID)
    public double cancel() {
        requireCanMoveTo(OrderStatus.CANCELLED);
        double refund = (status == OrderStatus.PAID) ? calculateTotal() : 0.00;
        status = OrderStatus.CANCELLED;
        return refund;
    }


    /** Throws IllegalStateException unless the order may move to the given status. */
    private void requireCanMoveTo(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot move order " + orderId
                    + " from " + status + " to " + next + ".");
        }
    }

    private void moveTo(OrderStatus next) {
        requireCanMoveTo(next);
        status = next;
    }

    private void requirePending() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Items can only be changed while the order is PENDING. Current status: "
                            + status);
        }
    }

    // Finds a line by product ID
    private OrderItem findLine(String productId) {
        if (productId == null) {
            return null;
        }
        String wanted = productId.trim();
        for (OrderItem line : items) {
            if (line.getProduct().getId().equalsIgnoreCase(wanted)) {
                return line;
            }
        }
        return null;
    }
}