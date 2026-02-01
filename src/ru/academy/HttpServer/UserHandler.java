package ru.academy.HttpServer;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class UserHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendMethodNotAllowed(exchange);
            return;
        }

        URI uri = exchange.getRequestURI();
        String query = uri.getQuery();
        Map<String, String> params = parseQueryParameters(query);

        String responseJson;

        if (params.containsKey("id")) {
            String id = params.get("id");
            responseJson = getUserById(id);
        } else {
            responseJson = getAllUsers();
        }

        byte[] responseBytes = responseJson.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, responseBytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }

    private Map<String, String> parseQueryParameters(String query) throws IOException {
        Map<String, String> params = new HashMap<>();

        if (query == null || query.isBlank()) {
            return params;
        }

        String[] pairs = query.split("&");

        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);
                params.put(key, value);
            }
        }

        return params;
    }

    private String getUserById(String id) {
        return "{\"id\": " + id + ", \"name\": \"Пользователь " + id + "\", \"email\": \"user" + id + "@example.com\"}";
    }

    private String getAllUsers() {
        // Это просто пример данных (заглушка). Потом заменишь на свои.
        return "[{\"id\": 1, \"name\": \"Иван\"}, {\"id\": 2, \"name\": \"Мария\"}]";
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
}
