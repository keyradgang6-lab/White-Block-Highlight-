package com.novautils.ai.chat;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.novautils.NovaUtilsClient;
import com.novautils.config.ConfigManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Minimal client for any OpenAI-compatible "/chat/completions" endpoint.
 * Configure config/novautils.json -> ai.endpointUrl / ai.apiKey / ai.model.
 * Nothing is wired to a hardcoded provider - bring your own endpoint.
 */
public final class ChatClient {

    private static final ChatClient INSTANCE = new ChatClient();

    public static ChatClient getInstance() {
        return INSTANCE;
    }

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "novautils-ai-chat");
        t.setDaemon(true);
        return t;
    });

    private final List<JsonObject> history = new ArrayList<>();
    private final Deque<Long> requestTimestamps = new ArrayDeque<>();

    private ChatClient() {}

    public boolean isConfigured() {
        String url = ConfigManager.get().ai.endpointUrl;
        return url != null && !url.isBlank();
    }

    public void reset() {
        history.clear();
    }

    private boolean rateLimited() {
        long now = System.currentTimeMillis();
        while (!requestTimestamps.isEmpty() && now - requestTimestamps.peekFirst() > 60_000) {
            requestTimestamps.pollFirst();
        }
        int max = Math.max(1, ConfigManager.get().ai.maxRequestsPerMinute);
        return requestTimestamps.size() >= max;
    }

    public void send(String userText, Consumer<String> onResult, Consumer<String> onError) {
        if (!isConfigured()) {
            onError.accept("NOT_CONFIGURED");
            return;
        }
        if (rateLimited()) {
            onError.accept("RATE_LIMITED");
            return;
        }
        requestTimestamps.addLast(System.currentTimeMillis());

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userText);
        history.add(userMsg);

        JsonObject body = new JsonObject();
        body.addProperty("model", ConfigManager.get().ai.model);
        JsonArray messages = new JsonArray();
        for (JsonObject m : history) messages.add(m);
        body.add("messages", messages);
        body.addProperty("max_tokens", 512);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ConfigManager.get().ai.endpointUrl))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + ConfigManager.get().ai.apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        executor.submit(() -> {
            try {
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() / 100 != 2) {
                    onError.accept("HTTP_" + response.statusCode());
                    return;
                }
                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                String content = json.getAsJsonArray("choices")
                        .get(0).getAsJsonObject()
                        .getAsJsonObject("message")
                        .get("content").getAsString();

                JsonObject assistantMsg = new JsonObject();
                assistantMsg.addProperty("role", "assistant");
                assistantMsg.addProperty("content", content);
                history.add(assistantMsg);

                onResult.accept(content);
            } catch (Exception e) {
                NovaUtilsClient.LOGGER.warn("[NovaUtils] AI chat request failed", e);
                onError.accept("EXCEPTION");
            }
        });
    }

    public void shutdown() {
        executor.shutdownNow();
        try {
            executor.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
        }
    }
}
