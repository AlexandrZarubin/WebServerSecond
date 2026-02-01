package ru.academy.HttpServer;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class SessionAwareHandler implements HttpHandler {

    private final SessionManager sessionManager;

    public SessionAwareHandler(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        SessionManager.Session session = sessionManager.getSession(exchange, true);

        Integer visits = (Integer) session.getAttribute("visits");

        if (visits == null) {
            visits = 0;
        }

        visits++;
        session.setAttribute("visits", visits);

        String response = "Вы посетили эту страницу " + visits + " раз(а).\n" + "Session ID: " + session.getId();

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

}
