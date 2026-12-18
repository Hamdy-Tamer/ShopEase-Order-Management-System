package payments;

/*
 A simulated mobile wallet linked to a phone number
 No fee. Declined if the balance is less than the amount to pay
*/

public class WalletPayment implements PaymentMethod {

    private final String phoneNumber;
    private double balance;


    public WalletPayment(String phoneNumber, double balance) {
        if (phoneNumber == null || !isValidPhone(phoneNumber.trim())) {
            throw new IllegalArgumentException(
                    "Phone number must be exactly 11 digits and start with 01.");
        }

        if (!(balance >= 0)) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }

        this.phoneNumber = phoneNumber.trim();
        this.balance = balance;
    }

    @Override
    public String getName() {
        return "Wallet " + phoneNumber;
    }

    @Override
    public double calculateFee(double orderTotal) {
        return 0.00;
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    private static boolean isValidPhone(String text) {
        if (text.length() != 11 || !text.startsWith("01")) {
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