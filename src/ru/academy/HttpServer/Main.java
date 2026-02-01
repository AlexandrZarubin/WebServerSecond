package ru.academy.HttpServer;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;

// делал на примере https://sky.pro/wiki/media/sozdanie-prostogo-http-servera-na-java-s-ispolzovaniem-tolko-java-se-api/

// Main                - точка входа в приложение
// ServerFactory       - создаёт HttpServer, настраивает ThreadPool, регистрирует контексты
// Router              - принимает и распределяет API-запросы (/api)
// StaticFileHandler   - отдаёт HTML / CSS / JS файлы
// HeaderFilter        - middleware (security headers, CORS, OPTIONS)
// SessionManager      - управление сессиями (cookie)
// SessionAwareHandler - пример использования сессии (/counter)
// LogoutHandler       - очистка сессии (/logout)

public class Main {

    public static void main(String[] args) throws IOException {
        HttpServer httpServer = ServerFactory.createServer();
        httpServer.start();
        System.out.println("Сервер запущен на порту 8080");
    }
}
