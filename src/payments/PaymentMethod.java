package payments;


public interface PaymentMethod {

    // short display name, Cash or Card
    String getName();

    double calculateFee(double orderTotal);

    boolean pay(double amount);
}