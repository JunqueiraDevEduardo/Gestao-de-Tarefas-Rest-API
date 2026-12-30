// Api.java - Stateless HTTP/JSON REST client for Spring Boot 4.2 using Bearer JWT authentication.

// Import Java 11+ standard HTTP client and UTF-8 / timeout utilities.
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

// Encapsulates all REST communication between the JavaFX desktop client and the Spring Boot API.
public class Api {

    // Default 24/7 Railway HTTPS endpoint (editable on the login screen, e.g., http://localhost:8080/api).
    public static final String DEFAULT_BASE = "https://gestao-de-tarefas-rest-api-production.up.railway.app/api";

    // Active API base URL (volatile for safe reads from background daemon threads).
    private volatile String baseUrl = DEFAULT_BASE;
    // Active Bearer JWT stored in memory after login/registration (cleared on logout/401).
    private volatile String jwtToken = null;

    // Immutable record wrapping an HTTP status code and raw UTF-8 response body.
    public record Resposta(int status, String texto) {

        // Return true when the server responded with a 2xx HTTP success status.
        public boolean ok() {
            return status >= 200 && status < 300;
        }

        // Parse the raw JSON response body into Java Maps/Lists using JsonSimples.
        public Object json() {
            return JsonSimples.ler(texto);
        }

        // Extract a human-readable error message from the standard Spring Boot JSON error payload.
        public String erro() {
            try {
                Object parsed = json();
                if (parsed instanceof Map<?, ?> m) {
                    if (m.get("message") != null) return m.get("message").toString();
                    if (m.get("erro") != null) return m.get("erro").toString();
                    if (m.get("error") != null) return m.get("error").toString();
                }
            } catch (Exception ignored) {
                // Fall back to generic HTTP status message if the body is not valid JSON.
            }
            return "HTTP Error " + status;
        }
    }

    // Reusable stateless HttpClient configured with HTTP/1.1, 10s connect timeout, and redirect support.
    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    // Normalize and update the target API base URL (automatically appending "/api" if omitted).
    public void setBaseUrl(String url) {
        if (url == null || url.isBlank()) {
            this.baseUrl = DEFAULT_BASE;
            return;
        }
        String clean = url.trim();
        // Strip trailing slashes to avoid double-slash URLs.
        while (clean.endsWith("/")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        // Ensure the base URL always terminates with "/api".
        if (!clean.endsWith("/api")) {
            clean = clean + "/api";
        }
        this.baseUrl = clean;
    }

    // Return the currently configured API base URL.
    public String getBaseUrl() {
        return baseUrl;
    }

    // Store the signed JWT returned by /api/auth/login or /api/auth/register.
    public void setToken(String token) {
        this.jwtToken = (token == null || token.isBlank()) ? null : token.trim();
    }

    // Clear the stored JWT upon logout or HTTP 401 session expiration.
    public void clearToken() {
        this.jwtToken = null;
    }

    // Send an HTTP GET request to the specified API path.
    public Resposta get(String caminho) throws IOException, InterruptedException {
        return enviar(pedido(caminho).GET().build());
    }

    // Send an HTTP POST request carrying a UTF-8 JSON body serialized from the given map.
    public Resposta post(String caminho, Map<String, ?> dados) throws IOException, InterruptedException {
        String body = (dados == null) ? "{}" : JsonSimples.escrever(dados);
        return enviar(pedido(caminho)
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build());
    }

    // Send an HTTP PUT request carrying a UTF-8 JSON body serialized from the given map.
    public Resposta put(String caminho, Map<String, ?> dados) throws IOException, InterruptedException {
        String body = (dados == null) ? "{}" : JsonSimples.escrever(dados);
        return enviar(pedido(caminho)
                .header("Content-Type", "application/json; charset=UTF-8")
                .PUT(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build());
    }

    // Build an HttpRequest.Builder pre-populated with timeout, JSON Accept, ngrok bypass, and Bearer JWT headers.
    private HttpRequest.Builder pedido(String caminho) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + caminho))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("ngrok-skip-browser-warning", "true");
        // Attach the Authorization: Bearer <JWT> header whenever authenticated.
        String token = this.jwtToken;
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }

    // Execute the compiled HttpRequest synchronously and wrap the UTF-8 response body.
    private Resposta enviar(HttpRequest pedido) throws IOException, InterruptedException {
        HttpResponse<String> r = http.send(pedido, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return new Resposta(r.statusCode(), r.body());
    }
}
