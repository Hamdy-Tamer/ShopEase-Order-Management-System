package orders;

import products.Product;

/*
 One line inside an order: a product and how many units of it the customer wants.
 The field is declared with the parent type Product, so this class works
 for every kind of product without knowing which one it holds.
 */
public class OrderItem {

    static final int MIN_QUANTITY = 1;
    static final int MAX_QUANTITY = 50;

    private final Product product;
    private int quantity;


    public OrderItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        validateQuantityRange(quantity);
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    // Asks the product for the price of this line's quantity
    public double getTotal() {
        return product.calculateItemTotal(quantity);
    }

    // Adds more units to this line.
    public void increaseQuantity(int extra) {
        if (extra < 1) {
            throw new IllegalArgumentException("Extra quantity must be at least 1.");
        }
        if ((long) quantity + extra > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between " + MIN_QUANTITY
                    + " and " + MAX_QUANTITY + ". This order already has " + quantity
                    + " of " + product.getName() + ".");
        }
        quantity += extra;
    }

    static void validateQuantityRange(int quantity) {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between " + MIN_QUANTITY
                    + " and " + MAX_QUANTITY + ".");
        }
    }
}