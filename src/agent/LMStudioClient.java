package agent;

// Partially AI-assisted: LM Studio integration.

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

public class LMStudioClient {
    private final HttpClient httpClient;
    private final URI endpoint;
    private final String model;

    public LMStudioClient(String baseUrl, String model) {
        this.endpoint = URI.create(baseUrl).resolve("/v1/chat/completions");
        this.model = Objects.requireNonNull(model, "Model cannot be null");
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    public LMResponse send(List<Message> messages)
            throws IOException, InterruptedException {
        JsonArray jsonMessages = new JsonArray();

        for (Message message : messages) {
            JsonObject jsonMessage = new JsonObject();
            jsonMessage.addProperty("role", message.getRole());
            jsonMessage.addProperty("content", message.getContent());
            jsonMessages.add(jsonMessage);
        }

        JsonObject payload = new JsonObject();
        payload.addProperty("model", model);
        payload.add("messages", jsonMessages);
        payload.addProperty("stream", false);

        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .timeout(Duration.ofSeconds(120))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        payload.toString(), StandardCharsets.UTF_8))
                .build();

        long started = System.nanoTime();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        double elapsedSeconds =
                (System.nanoTime() - started) / 1_000_000_000.0;

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("LM Studio returned HTTP "
                    + response.statusCode() + ": " + response.body());
        }

        try {
            JsonObject json =
                    JsonParser.parseString(response.body()).getAsJsonObject();

            String answer = json.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

            JsonObject usage = json.getAsJsonObject("usage");
            int promptTokens = usage.get("prompt_tokens").getAsInt();
            int completionTokens = usage.get("completion_tokens").getAsInt();

            return new LMResponse(
                    answer, promptTokens, completionTokens, elapsedSeconds);
        } catch (RuntimeException e) {
            throw new IOException(
                    "LM Studio returned an unexpected JSON response", e);
        }
    }
}