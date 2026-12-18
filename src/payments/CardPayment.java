package payments;

/*
 A simulated debit or credit card
 Fee is 2% of the order total. Declined if the amount is above the available limit
*/

public class CardPayment implements PaymentMethod {

    private static final double FEE_RATE = 0.02;

    private final String cardHolderName;
    private final String cardNumber;
    private double availableLimit;


    public CardPayment(String cardHolderName, String cardNumber, double availableLimit) {
        if (cardHolderName == null || cardHolderName.isBlank()) {
            throw new IllegalArgumentException("Card holder name cannot be empty.");
        }

        if (cardNumber == null || !isSixteenDigits(cardNumber.trim())) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }

        if (!(availableLimit > 0)) {
            throw new IllegalArgumentException("Available limit must be greater than 0.");
        }

        this.cardHolderName = cardHolderName.trim();
        this.cardNumber = cardNumber.trim();
        this.availableLimit = availableLimit;
    }


    @Override
    public String getName() {
        return "Card ending " + cardNumber.substring(cardNumber.length() - 4);
    }

    @Override
    public double calculateFee(double orderTotal) {
        return orderTotal * FEE_RATE;
    }

    @Override
    public boolean pay(double amount) {
        if (amount <= availableLimit) {
            availableLimit -= amount;
            return true;
        }
        return false;
    }

    private static boolean isSixteenDigits(String text) {
        if (text.length() != 16) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}