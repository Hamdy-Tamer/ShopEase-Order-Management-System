package products;

/*
 A product that becomes cheaper when bought in large quantities
 If the quantity reaches the bulk threshold, a percentage discount
 is taken off the whole amount
*/

public class BulkProduct extends Product {

    private final int bulkThreshold;
    private final double discountPercent;

    public BulkProduct(String id, String name, double basePrice,
                       int bulkThreshold, double discountPercent) {
        super(id, name, basePrice);
        if (bulkThreshold < 2) {
            throw new IllegalArgumentException("Bulk threshold must be at least 2.");
        }
        if (!(discountPercent > 0 && discountPercent <= 50)) {
            throw new IllegalArgumentException(
                    "Discount percent must be greater than 0 and at most 50.");
        }
        this.bulkThreshold = bulkThreshold;
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        double amount = getBasePrice() * quantity;
        if (quantity >= bulkThreshold) {
            amount -= amount * discountPercent / 100.0;
        }
        return amount;
    }

    @Override
    public String getPricingNote() {
        return formatPercent(discountPercent) + "% off when buying " + bulkThreshold + " or more";
    }


    private String formatPercent(double percent) {
        if (percent == Math.floor(percent)) {
            return String.valueOf((long) percent);
        }
        return String.valueOf(percent);
    }
}