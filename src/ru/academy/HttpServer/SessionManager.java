package ru.academy.HttpServer;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final String cookieName = "JSESSIONID";

    public Session getSession(HttpExchange exchange, boolean create) {

        String sessionId = getSessionIdFromCookie(exchange);
        Session session = null;

        if (sessionId != null) {
            session = sessions.get(sessionId);
        }

        if (session == null && create) {
            sessionId = UUID.randomUUID().toString();
            session = new Session(sessionId);
            sessions.put(sessionId, session);
            setCookie(exchange, sessionId);
        }

        return session;
    }

    private String getSessionIdFromCookie(HttpExchange exchange) {
        Headers headers = exchange.getRequestHeaders();
        String cookieHeader = headers.getFirst("Cookie");

        if (cookieHeader == null) {
            return null;
        }

        String[] cookies = cookieHeader.split(";");
        for (String cookie : cookies) {
            cookie = cookie.trim();
            if (cookie.startsWith(cookieName + "=")) {
                return cookie.substring(cookieName.length() + 1);
            }
        }

        return null;
    }

    private void setCookie(HttpExchange exchange, String sessionId) {
        exchange.getResponseHeaders().add("Set-Cookie", cookieName + "=" + sessionId + "; Path=/; HttpOnly"
        );
    }

    public void invalidateSession(HttpExchange exchange) {

        String sessionId = getSessionIdFromCookie(exchange);

        if (sessionId != null) {
            sessions.remove(sessionId);
        }

        deleteCookie(exchange);
    }

    private void deleteCookie(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Set-Cookie", cookieName + "=; Path=/; Max-Age=0; HttpOnly"
        );
    }

    public static class Session {

        private final String id;
        private final Map<String, Object> attributes = new ConcurrentHashMap<>();

        public Session(String id) {
            this.id = id;
        }

        public Object getAttribute(String key) {
            return attributes.get(key);
        }

        public void setAttribute(String key, Object value) {
            attributes.put(key, value);
        }

        public String getId() {
            return id;
        }
    }
}
