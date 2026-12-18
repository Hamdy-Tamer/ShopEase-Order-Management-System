package products;

import java.util.Locale;

/*
 A breakable product that needs special packaging, charged per unit:
 (base price + packaging fee) x quantity
*/
public class FragileProduct extends Product {

    private final double packagingFee;


    public FragileProduct(String id, String name, double basePrice, double packagingFee) {
        super(id, name, basePrice);

        if (!(packagingFee >= 0)) {
            throw new IllegalArgumentException("Packaging fee cannot be negative.");
        }
        this.packagingFee = packagingFee;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        return (getBasePrice() + packagingFee) * quantity;
    }

    @Override
    public String getPricingNote() {
        return String.format(Locale.US, "+ %.2f packaging fee per unit", packagingFee);
    }
}