package ru.academy.HttpServer;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class CreateUserHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendMethodNotAllowed(exchange);
            return;
        }

        Headers headers = exchange.getRequestHeaders();
        String contentType = headers.getFirst("Content-Type");

        if (contentType == null || !contentType.toLowerCase().contains("application/json")) {
            sendBadRequest(exchange, "Content-Type must be application/json");
            return;
        }

        try (InputStream is = exchange.getRequestBody()) {

            String requestBody = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> userData = parseJson(requestBody);

            if (!userData.containsKey("name") || !userData.containsKey("email")) {
                sendBadRequest(exchange, "Name and email are required");
                return;
            }

            String responseJson = createUser(userData);
            byte[] responseBytes = responseJson.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(201, responseBytes.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }

        } catch (Exception e) {
            sendInternalError(exchange, e.getMessage());
        }
    }

    private Map<String, String> parseJson(String json) {
        Map<String, String> result = new HashMap<>();

        String content = json.replaceAll("[{}\"]", "").trim();
        if (content.isBlank()) {
            return result;
        }

        String[] pairs = content.split(",");

        for (String pair : pairs) {
            String[] keyValue = pair.split(":", 2);
            if (keyValue.length == 2) {
                result.put(keyValue[0].trim(), keyValue[1].trim());
            }
        }

        return result;
    }

    private String createUser(Map<String, String> userData) {
        int id = (int) (Math.random() * 1000);
        return "{\"id\": " + id +
                ", \"name\": \"" + userData.get("name") +
                "\", \"email\": \"" + userData.get("email") +
                "\", \"status\": \"created\"}";
    }

    private void sendMethodNotAllowed(HttpExchange exchange) throws IOException {
        String responseJson = "{\"error\": \"Method not allowed\"}";
        byte[] responseBytes = responseJson.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(405, responseBytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }

    private void sendBadRequest(HttpExchange exchange, String message) throws IOException {
        String responseJson = "{\"error\": \"" + message + "\"}";
        byte[] responseBytes = responseJson.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(400, responseBytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }

    private void sendInternalError(HttpExchange exchange, String message) throws IOException {
        String responseJson = "{\"error\": \"Internal server error\", \"message\": \"" + message + "\"}";
        byte[] responseBytes = responseJson.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(500, responseBytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }
}
