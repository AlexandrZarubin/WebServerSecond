package ru.academy.HttpServer;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ServerFactory {

    public static HttpServer createServer() throws IOException {

        int availableProcessorCores = Runtime.getRuntime().availableProcessors();
        int threadCount = availableProcessorCores * 2;

        ThreadPoolExecutor requestThreadPoolExecutor = (ThreadPoolExecutor) Executors.newFixedThreadPool(threadCount);

        requestThreadPoolExecutor.setKeepAliveTime(30, TimeUnit.SECONDS);
        requestThreadPoolExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        InetSocketAddress serverSocketAddress = new InetSocketAddress("0.0.0.0", 8080);
        int connectionBacklog = 100;

        HttpServer httpServer = HttpServer.create(serverSocketAddress, connectionBacklog);
        httpServer.setExecutor(requestThreadPoolExecutor);

        Router router = new Router();
        httpServer.createContext("/api", new HeaderFilter(router).wrap());

        httpServer.createContext("/", new HeaderFilter(new StaticFileHandler("public")).wrap());

        SessionManager sessionManager = new SessionManager();
        httpServer.createContext("/counter", new HeaderFilter(new SessionAwareHandler(sessionManager)).wrap());
        httpServer.createContext("/logout", new HeaderFilter(new LogoutHandler(sessionManager)).wrap());


        // Маршруты
        router.addRoute("/api/users", "GET", new UserHandler());
        router.addRoute("/api/users", "POST", new CreateUserHandler());

        router.addRoute("/api/products", "GET", new ProductsGetHandler());
        router.addRoute("/api/orders", "GET", new OrdersGetHandler());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Останавливаем сервер...");
            httpServer.stop(5);
            requestThreadPoolExecutor.shutdown();
            System.out.println("Сервер остановлен");
        }));

        return httpServer;
    }
}
