package app;

import java.util.ArrayList;
import java.util.List;

import orders.Order;
import products.BulkProduct;
import products.FragileProduct;
import products.Product;
import products.RegularProduct;

/*
 Keeps the product catalog and all orders in memory, and creates new orders
 with unique IDs.
 Here we decide which product is Regular, Bulk or Fragile.
*/
public class Store {

    private final List<Product> catalog = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private int nextOrderNumber = 1001;

    public Store() {
        catalog.add(new RegularProduct("P1", "Wireless Mouse", 350.00));
        catalog.add(new BulkProduct("P2", "USB-C Cable", 120.00, 5, 10));
        catalog.add(new FragileProduct("P3", "Glass Vase", 480.00, 30.00));
        catalog.add(new BulkProduct("P4", "Notebook A5", 45.00, 10, 15));
        catalog.add(new RegularProduct("P5", "Desk Lamp", 900.00));
        catalog.add(new FragileProduct("P6", "Ceramic Mug Set", 260.00, 20.00));
    }

    // All products in the order they were added, as a read-only list
    public List<Product> getCatalog() {
        return List.copyOf(catalog);
    }

    // Finds a product by ID, ignoring case and surrounding spaces.

    public Product findProduct(String productId) {
        if (productId != null) {
            String wanted = productId.trim();
            for (Product product : catalog) {
                if (product.getId().equalsIgnoreCase(wanted)) {
                    return product;
                }
            }
        }
        throw new IllegalArgumentException(
                "Product not found: " + (productId == null ? "" : productId.trim()));
    }

    /*
     Creates a new order with the next ID and stores it.
     If the customer name is invalid, nothing is stored and the counter does not move.
     */
    public Order createOrder(String customerName) {
        Order order = new Order("ORD-" + nextOrderNumber, customerName); // may throw
        orders.add(order);
        nextOrderNumber++;
        return order;
    }

    // Finds an order by ID, ignoring case and surrounding spaces
    public Order findOrder(String orderId) {
        if (orderId != null) {
            String wanted = orderId.trim();
            for (Order order : orders) {
                if (order.getOrderId().equalsIgnoreCase(wanted)) {
                    return order;
                }
            }
        }
        throw new IllegalArgumentException(
                "Order not found: " + (orderId == null ? "" : orderId.trim()));
    }

    // All orders in the order they were created, as a read-only list
    public List<Order> getAllOrders() {
        return List.copyOf(orders);
    }
}