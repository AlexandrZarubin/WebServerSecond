package ru.academy.HttpServer;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Router implements HttpHandler {

    private final List<Route> routes = new ArrayList<>();

    public void addRoute(String path, String method, HttpHandler handler) {
        routes.add(new Route(path, method, handler));
    }

    @Override
    public void handle(HttpExchange httpExchange) throws IOException {

        String requestPath = httpExchange.getRequestURI().getPath();
        String requestMethod = httpExchange.getRequestMethod();

        if (requestPath.endsWith("/") && requestPath.length() > 1) {
            requestPath = requestPath.substring(0, requestPath.length() - 1);
        }

        boolean pathExists = false;

        for (Route route : routes) {
            if (route.getPath().equals(requestPath)) {
                pathExists = true;
                if (route.getMethod().equalsIgnoreCase(requestMethod)) {
                    route.getHandler().handle(httpExchange);
                    return;
                }
            }
        }

        if (pathExists) {
            sendText(httpExchange, 405, "Method Not Allowed");
        } else {
            sendText(httpExchange, 404, "Not Found");
        }
    }

    private void sendText(HttpExchange httpExchange, int statusCode, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        httpExchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        httpExchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream outputStream = httpExchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }
}
