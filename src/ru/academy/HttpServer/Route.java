package ru.academy.HttpServer;

import com.sun.net.httpserver.HttpHandler;

public class Route {

    private final String path;
    private final String method;
    private final HttpHandler handler;

    public Route(String path, String method, HttpHandler handler) {
        this.path = path;
        this.method = method;
        this.handler = handler;
    }

    public String getPath() {
        return path;
    }

    public String getMethod() {
        return method;
    }

    public HttpHandler getHandler() {
        return handler;
    }
}
