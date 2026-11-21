package Questions.DigitalWallet.service.gateway;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class HostedPaymentApi {
    private static final Pattern JSON_TOKEN = Pattern.compile(
            "\"(?:[^\"\\\\]|\\\\.)*\"|[{}\\[\\],:]|[^\\s{}\\[\\],:\"]+");

    private final HttpClient client;
    private final URI baseUri;
    private final String authorization;

    HostedPaymentApi(HttpClient client, URI baseUri, String authorization) {
        this.client = client;
        this.baseUri = baseUri;
        this.authorization = authorization;
    }

    Map<String, String> post(String path, String contentType, String body) {
        return send(request(path).header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofString(body)).build());
    }

    Map<String, String> get(String path, String reference, String prefix) {
        if (reference == null || !reference.matches(Pattern.quote(prefix) + "[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException("Invalid payment reference");
        }
        return send(request(path + "/" + reference).GET().build());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(baseUri.resolve(path))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", authorization)
                .header("Accept", "application/json");
    }

    private Map<String, String> send(HttpRequest request) {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                throw new IllegalStateException("Payment provider returned HTTP " + response.statusCode());
            }
            return topLevelFields(response.body());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Payment request interrupted", ex);
        } catch (IOException ex) {
            throw new IllegalStateException("Payment provider request failed", ex);
        }
    }

    // Extract the provider's top-level scalar fields. Skip nested objects and arrays.
    private static Map<String, String> topLevelFields(String body) {
        Matcher tokens = JSON_TOKEN.matcher(body);
        if (!tokens.find() || !tokens.group().equals("{")) {
            throw new IllegalStateException("Expected a payment provider JSON object");
        }
        Map<String, String> fields = new HashMap<>();
        while (tokens.find() && !tokens.group().equals("}")) {
            String key = tokens.group();
            if (!key.startsWith("\"") || !tokens.find() || !tokens.group().equals(":") || !tokens.find()) {
                break;
            }
            String value = tokens.group();
            if (value.equals("{") || value.equals("[")) {
                int depth = 1;
                while (depth > 0 && tokens.find()) {
                    switch (tokens.group()) {
                        case "{", "[" -> depth++;
                        case "}", "]" -> depth--;
                    }
                }
            } else {
                fields.put(unquote(key), unquote(value));
            }
            if (!tokens.find()) {
                break;
            }
            if (tokens.group().equals("}")) {
                return fields;
            }
            if (!tokens.group().equals(",")) {
                break;
            }
        }
        throw new IllegalStateException("Invalid payment provider JSON object");
    }

    private static String unquote(String value) {
        if (!value.startsWith("\"")) {
            return value;
        }
        StringBuilder decoded = new StringBuilder();
        for (int index = 1; index < value.length() - 1; index++) {
            char character = value.charAt(index);
            if (character == '\\') {
                char escape = value.charAt(++index);
                if (escape == 'u') {
                    decoded.append((char) Integer.parseInt(value.substring(index + 1, index + 5), 16));
                    index += 4;
                    continue;
                }
                character = switch (escape) {
                    case '"', '\\', '/' -> escape;
                    case 'b' -> '\b';
                    case 'f' -> '\f';
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    case 't' -> '\t';
                    default -> throw new IllegalStateException("Invalid payment provider JSON escape");
                };
            }
            decoded.append(character);
        }
        return decoded.toString();
    }

    static PaymentGatewayProvider.Checkout checkout(Map<String, String> fields, String prefix, String urlField) {
        String reference = fields.getOrDefault("id", "");
        String url = fields.getOrDefault(urlField, "");
        if (!reference.matches(Pattern.quote(prefix) + "[A-Za-z0-9_]+") || !url.startsWith("https://")) {
            throw new IllegalStateException("Payment provider did not return a valid checkout");
        }
        return new PaymentGatewayProvider.Checkout(reference, url);
    }

    static String required(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value;
    }
}
