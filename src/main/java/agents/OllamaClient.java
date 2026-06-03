package agents;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OllamaClient {

    private static final URI DEFAULT_URI = URI.create("http://localhost:11434/api/generate");
    private static final Duration REQUEST_TIMEOUT = Duration.ofMinutes(3);
    private static final Pattern RESPONSE_PATTERN = Pattern.compile(
            "\"response\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
    );

    private final HttpClient httpClient;
    private final URI endpoint;
    private final String model;
    private final boolean configured;

    public OllamaClient() {
        Map<String, String> dotenv = readDotenv();
        String configuredEndpoint = Optional.ofNullable(System.getenv("OLLAMA_HOST"))
                .filter(value -> !value.isBlank())
                .orElse(dotenv.get("OLLAMA_HOST"));
        String configuredModel = Optional.ofNullable(System.getenv("OLLAMA_MODEL"))
                .filter(value -> !value.isBlank())
                .orElse(dotenv.get("OLLAMA_MODEL"));

        this.endpoint = URI.create(Optional.ofNullable(configuredEndpoint)
                .filter(value -> !value.isBlank())
                .orElse(DEFAULT_URI.toString()));
        this.model = Optional.ofNullable(configuredModel)
                .filter(value -> !value.isBlank())
                .orElse("medgemma:4b");
        this.configured = configuredEndpoint != null && !configuredEndpoint.isBlank()
                && configuredModel != null && !configuredModel.isBlank();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public boolean isConfigured() {
        return configured;
    }

    public String complete(String instructions, String input) throws IOException, InterruptedException {
        if (!isConfigured()) {
            throw new IllegalStateException("OLLAMA_MODEL is not set");
        }

        String body = """
                {
                  "model": "%s",
                  "system": "%s",
                  "prompt": "%s",
                  "stream": false,
                  "keep_alive": "10m",
                  "options": {
                    "num_predict": 128
                  }
                }
                """.formatted(escapeJson(model), escapeJson(instructions), escapeJson(input));

        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Ollama API returned HTTP " + response.statusCode() + ": " + response.body());
        }

        return extractResponseText(response.body());
    }

    private static String extractResponseText(String responseBody) throws IOException {
        Matcher matcher = RESPONSE_PATTERN.matcher(responseBody);
        if (!matcher.find()) {
            throw new IOException("Ollama response did not contain response text");
        }
        return unescapeJson(matcher.group(1)).trim();
    }

    private static String escapeJson(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            switch (current) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (current < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) current));
                    } else {
                        escaped.append(current);
                    }
                }
            }
        }
        return escaped.toString();
    }

    private static String unescapeJson(String value) throws IOException {
        StringBuilder unescaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current != '\\') {
                unescaped.append(current);
                continue;
            }

            if (++i >= value.length()) {
                throw new IOException("Invalid JSON escape sequence");
            }

            char escaped = value.charAt(i);
            switch (escaped) {
                case '"' -> unescaped.append('"');
                case '\\' -> unescaped.append('\\');
                case '/' -> unescaped.append('/');
                case 'b' -> unescaped.append('\b');
                case 'f' -> unescaped.append('\f');
                case 'n' -> unescaped.append('\n');
                case 'r' -> unescaped.append('\r');
                case 't' -> unescaped.append('\t');
                case 'u' -> {
                    if (i + 4 >= value.length()) {
                        throw new IOException("Invalid JSON unicode escape sequence");
                    }
                    String hex = value.substring(i + 1, i + 5);
                    unescaped.append((char) Integer.parseInt(hex, 16));
                    i += 4;
                }
                default -> throw new IOException("Unsupported JSON escape sequence: \\" + escaped);
            }
        }
        return unescaped.toString();
    }

    private static Map<String, String> readDotenv() {
        Map<String, String> values = new HashMap<>();
        Path dotenvPath = Path.of(".env");
        if (!Files.exists(dotenvPath)) {
            return values;
        }

        try {
            for (String line : Files.readAllLines(dotenvPath, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                int separator = trimmed.indexOf('=');
                if (separator <= 0) {
                    continue;
                }

                String key = trimmed.substring(0, separator).trim();
                String value = trimmed.substring(separator + 1).trim();
                values.put(key, stripOptionalQuotes(value));
            }
        } catch (IOException e) {
            System.err.println("Could not read .env: " + e.getMessage());
        }

        return values;
    }

    private static String stripOptionalQuotes(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
