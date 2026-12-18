package app;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

import orders.Order;
import orders.OrderItem;
import payments.CardPayment;
import payments.CashOnDelivery;
import payments.PaymentMethod;
import payments.WalletPayment;
import products.Product;


public class Main {

    private static final String LINE = "----------------------------------------------";

    private static final Store store = new Store();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            boolean running = true;
            while (running) {
                printMenu();
                try {
                    int choice = readInt("Choose an option: ");
                    running = handle(choice);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            // Input ended (for example Ctrl+D): leave quietly.
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    // Main Menu
    private static void printMenu() {
        System.out.println();
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
    }

    // Menu choices
    private static boolean handle(int choice) {
        switch (choice) {
            case 1:
                viewProducts();
                break;
            case 2:
                createOrder();
                break;
            case 3:
                addProduct();
                break;
            case 4:
                removeProduct();
                break;
            case 5:
                viewOrder();
                break;
            case 6:
                payForOrder();
                break;
            case 7:
                shipOrder();
                break;
            case 8:
                deliverOrder();
                break;
            case 9:
                cancelOrder();
                break;
            case 10:
                viewAllOrders();
                break;
            case 0:
                return false;
            default:
                System.out.println("Error: Invalid option. Please choose a number from the menu.");
        }
        return true;
    }

    // menu options
    private static void viewProducts() {
        System.out.println("--- Product Catalog ---");
        System.out.printf("%-4s %-18s %8s  %s%n", "ID", "Name", "Price", "Pricing");
        for (Product p : store.getCatalog()) {
            System.out.printf("%-4s %-18s %8s  %s%n",
                    p.getId(), p.getName(), money(p.getBasePrice()), p.getPricingNote());
        }
    }

    private static void createOrder() {
        String name = readLine("Customer name: ");
        Order order = store.createOrder(name);
        System.out.println("Order " + order.getOrderId() + " created for "
                + order.getCustomerName() + ". Status: " + order.getStatus());
    }

    private static void addProduct() {
        Order order = store.findOrder(readLine("Order ID: "));
        Product product = store.findProduct(readLine("Product ID: "));
        int quantity = readInt("Quantity: ");
        OrderItem line = order.addItem(product, quantity);
        System.out.println("Added " + quantity + " x " + product.getName() + " to "
                + order.getOrderId() + ". Now: quantity " + line.getQuantity()
                + ", line total " + money(line.getTotal()));
    }

    private static void removeProduct() {
        Order order = store.findOrder(readLine("Order ID: "));
        Product product = store.findProduct(readLine("Product ID: "));
        order.removeItem(product.getId());
        System.out.println("Removed " + product.getId() + " from " + order.getOrderId()
                + ". New total: " + money(order.calculateTotal()));
    }

    private static void viewOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        System.out.println(LINE);
        System.out.println("Order: " + order.getOrderId() + "   Customer: " + order.getCustomerName());
        System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");
        System.out.println(LINE);
        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) {
            System.out.println("(no items yet)");
        } else {
            System.out.printf("%-3s %-18s %4s %12s%n", "#", "Product", "Qty", "Line Total");
            int number = 1;
            for (OrderItem line : items) {
                System.out.printf("%-3d %-18s %4d %12s%n", number++,
                        line.getProduct().getName(), line.getQuantity(), money(line.getTotal()));
            }
        }
        System.out.println(LINE);
        System.out.println("Order Total: " + money(order.calculateTotal()));
        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.println("Fee: " + money(order.getPaymentFee())
                    + " | Amount charged: " + money(order.getAmountPaid()));
        }
    }

    private static void payForOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        System.out.println("Order total: " + money(order.calculateTotal()));
        System.out.println("Payment method: 1. Cash on Delivery 2. Card 3. Wallet");
        int choice = readInt("Choose method: ");

        // Choosing which object to create is fine; after that we only use PaymentMethod.
        PaymentMethod method;
        switch (choice) {
            case 1:
                method = new CashOnDelivery();
                break;
            case 2:
                String holder = readLine("Card holder name: ");
                String number = readLine("Card number: ");
                double limit = readDouble("Available limit: ");
                method = new CardPayment(holder, number, limit);
                break;
            case 3:
                String phone = readLine("Phone number: ");
                double balance = readDouble("Balance: ");
                method = new WalletPayment(phone, balance);
                break;
            default:
                throw new IllegalArgumentException("Invalid payment method. Choose 1, 2 or 3.");
        }

        if (order.pay(method)) {
            System.out.println("Payment successful with " + method.getName() + ".");
            System.out.println("Order total: " + money(order.calculateTotal())
                    + " | Fee: " + money(order.getPaymentFee())
                    + " | Amount charged: " + money(order.getAmountPaid()));
            System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        } else {
            System.out.println("Payment declined by " + method.getName() + ". Order "
                    + order.getOrderId() + " is still " + order.getStatus() + ".");
        }
    }

    private static void shipOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void deliverOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void cancelOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        double refund = order.cancel();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        if (refund > 0) {
            System.out.println("Refund: " + money(refund) + " (the payment fee of "
                    + money(order.getPaymentFee()) + " is not refunded)");
        } else {
            System.out.println("No refund needed.");
        }
    }

    private static void viewAllOrders() {
        List<Order> all = store.getAllOrders();
        if (all.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        System.out.println("--- All Orders ---");
        System.out.printf("%-9s %-15s %5s %10s  %s%n", "Order ID", "Customer", "Lines", "Total", "Status");
        for (Order o : all) {
            System.out.printf("%-9s %-15s %5d %10s  %s%n", o.getOrderId(), o.getCustomerName(),
                    o.getItems().size(), money(o.calculateTotal()), o.getStatus());
        }
    }

    // input / output helpers
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private static int readInt(String prompt) {
        String text = readLine(prompt).trim();
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private static double readDouble(String prompt) {
        String text = readLine(prompt).trim();
        try {
            double value = Double.parseDouble(text);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    // Always two decimal places
    private static String money(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
}