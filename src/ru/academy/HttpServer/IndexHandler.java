package ru.academy.HttpServer;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class IndexHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String requestPath = exchange.getRequestURI().getPath();

        if (!requestPath.equals("/") && !requestPath.equals("/index.html")) {
            exchange.sendResponseHeaders(404, -1);
            return;
        }

        Path indexFilePath = Path.of("index.html");

        if (!Files.exists(indexFilePath)) {
            String message = "index.html не найден. Положи index.html в корень проекта.";
            byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(404, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
            return;
        }

        byte[] htmlBytes = Files.readAllBytes(indexFilePath);

        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, htmlBytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(htmlBytes);
        }
    }
}
