package Questions.DigitalWallet.service.gateway;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

public final class StripePaymentGatewayProvider implements PaymentGatewayProvider {
    private static final String SESSIONS = "/v1/checkout/sessions";
    private final HostedPaymentApi api;
    private final String successUrl;

    public StripePaymentGatewayProvider(String secretKey, String successUrl) {
        this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build(),
                URI.create("https://api.stripe.com"), secretKey, successUrl);
    }

    StripePaymentGatewayProvider(HttpClient client, URI baseUri, String secretKey, String successUrl) {
        api = new HostedPaymentApi(client, baseUri,
                "Bearer " + HostedPaymentApi.required(secretKey, "Stripe secret key"));
        this.successUrl = HostedPaymentApi.required(successUrl, "Stripe success URL");
    }

    @Override
    public String getName() {
        return "stripe";
    }

    @Override
    public String initiatePayment(String accountNumber, long amountMinor, String paymentMethod,
                                  Map<String, String> paymentDetails) {
        return createCheckout(accountNumber, amountMinor, paymentMethod, paymentDetails).reference();
    }

    @Override
    public Checkout createCheckout(String accountNumber, long amountMinor, String paymentMethod,
                                   Map<String, String> paymentDetails) {
        String form = "mode=payment&line_items[0][quantity]=1"
                + "&line_items[0][price_data][currency]=inr"
                + "&line_items[0][price_data][unit_amount]=" + amountMinor
                + "&line_items[0][price_data][product_data][name]=Wallet+deposit"
                + "&client_reference_id=" + URLEncoder.encode(accountNumber, StandardCharsets.UTF_8)
                + "&success_url=" + URLEncoder.encode(successUrl, StandardCharsets.UTF_8);
        return HostedPaymentApi.checkout(api.post(SESSIONS, "application/x-www-form-urlencoded", form),
                "cs_", "url");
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
        Map<String, String> session = api.get(SESSIONS, providerRef, "cs_");
        if (!providerRef.equals(session.get("id")) || !"inr".equals(session.get("currency"))
                || !"payment".equals(session.get("mode"))
                || (expectedAmount != null && !expectedAmount.equals(session.get("amount_total")))) {
            return false;
        }
        return switch (status) {
            case "COMPLETED" -> "complete".equals(session.get("status")) && "paid".equals(session.get("payment_status"));
            case "FAILED" -> "expired".equals(session.get("status")) && "unpaid".equals(session.get("payment_status"));
            default -> false;
        };
    }
}
