package Questions.DigitalWallet.service.gateway;

import java.util.Map;

public interface PaymentGatewayProvider {
    String getName();
    String initiatePayment(String accountNumber, long amountMinor, String paymentMethod, Map<String, String> paymentDetails);
    boolean verifyCallback(String providerRef, String status);

    default Checkout createCheckout(String accountNumber, long amountMinor, String paymentMethod,
                                    Map<String, String> paymentDetails) {
        return new Checkout(initiatePayment(accountNumber, amountMinor, paymentMethod, paymentDetails), null);
    }

    default boolean verifyCallback(String providerRef, String status, long amountMinor) {
        return verifyCallback(providerRef, status);
    }

    record Checkout(String reference, String url) {}
}


