package Questions.DigitalWallet.service.gateway;

import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;

public final class RazorpayPaymentGatewayProvider implements PaymentGatewayProvider {
    private static final String LINKS = "/v1/payment_links";
    private final HostedPaymentApi api;

    public RazorpayPaymentGatewayProvider(String keyId, String keySecret) {
        this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build(),
                URI.create("https://api.razorpay.com"), keyId, keySecret);
    }

    RazorpayPaymentGatewayProvider(HttpClient client, URI baseUri, String keyId, String keySecret) {
        String credentials = HostedPaymentApi.required(keyId, "Razorpay key ID") + ":"
                + HostedPaymentApi.required(keySecret, "Razorpay key secret");
        api = new HostedPaymentApi(client, baseUri,
                "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8)));
    }

    @Override
    public String getName() {
        return "razorpay";
    }

    @Override
    public String initiatePayment(String accountNumber, long amountMinor, String paymentMethod,
                                  Map<String, String> paymentDetails) {
        return createCheckout(accountNumber, amountMinor, paymentMethod, paymentDetails).reference();
    }

    @Override
    public Checkout createCheckout(String accountNumber, long amountMinor, String paymentMethod,
                                   Map<String, String> paymentDetails) {
        String body = String.format(Locale.ROOT, """
                {"amount":%d,"currency":"INR","accept_partial":false,"description":"Wallet deposit"}
                """, amountMinor);
        return HostedPaymentApi.checkout(api.post(LINKS, "application/json", body), "plink_", "short_url");
    }

    @Override
    public boolean verifyCallback(String providerRef, String status) {
        return verifyCallback(providerRef, status, null);
    }

    @Override
    public boolean verifyCallback(String providerRef, String status, long amountMinor) {
        return verifyCallback(providerRef, status, Long.toString(amountMinor));
    }

    private boolean verifyCallback(String providerRef, String status, String expectedAmount) {
        Map<String, String> link = api.get(LINKS, providerRef, "plink_");
        if (!providerRef.equals(link.get("id")) || !"INR".equals(link.get("currency"))
                || (expectedAmount != null && !expectedAmount.equals(link.get("amount")))) {
            return false;
        }
        String linkStatus = link.get("status");
        return switch (status) {
            case "COMPLETED" -> "paid".equals(linkStatus) && link.getOrDefault("amount", "").matches("[1-9][0-9]*")
                    && link.get("amount").equals(link.get("amount_paid"));
            case "FAILED" -> ("expired".equals(linkStatus) || "cancelled".equals(linkStatus))
                    && "0".equals(link.get("amount_paid"));
            default -> false;
        };
    }
}
