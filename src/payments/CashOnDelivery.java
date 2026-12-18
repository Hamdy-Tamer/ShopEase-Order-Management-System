package payments;

/*
 The customer pays the courier in cash when the order arrives.
 Fixed fee of 25.00. Declined if the amount is more than 5000.00
 */

public class CashOnDelivery implements PaymentMethod {

    private static final double FEE = 25.00;
    private static final double MAX_AMOUNT = 5000.00;

    public CashOnDelivery() {
    }

    @Override
    public String getName() {
        return "Cash on Delivery";
    }

    @Override
    public double calculateFee(double orderTotal) {
        return FEE;
    }

    @Override
    public boolean pay(double amount) {
        return amount <= MAX_AMOUNT;
    }
}