package ru.academy.HttpServer;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public class HeaderFilter {

    private final HttpHandler nextHandler;

    public HeaderFilter(HttpHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    public HttpHandler wrap() {
        return exchange -> {

            Headers headers = exchange.getResponseHeaders();

            headers.set("X-XSS-Protection", "1; mode=block");
            headers.set("X-Frame-Options", "DENY");
            headers.set(
                    "Content-Security-Policy",
                    "default-src 'self'; script-src 'self'; style-src 'self'"
            );



            if (exchange.getRequestURI().getPath().startsWith("/api")) {

                headers.set("Access-Control-Allow-Origin", "*");
                headers.set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
                headers.set("Access-Control-Allow-Headers", "Content-Type, Authorization");

                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }
            }

            nextHandler.handle(exchange);
        };
    }
}
