package com.example.todoapp;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.example.todoapp.controller.TaskController;
import com.example.todoapp.dao.TaskDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.example.todoapp.service.TaskService;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Application {

    private static final Logger log = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) throws Exception {
        // Chaîne de dépendances : DAO → Service → Controller
        TaskDao dao = new TaskDao();
        TaskService service = new TaskService(dao);         // ← NOUVEAU
        TaskController controller = new TaskController(service); // ← modifié

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/tasks", controller::handle);
        server.setExecutor(null);
        server.start();
        log.info("HTTP server started on http://localhost:8080");
    }

    // Méthode utilitaire partagée — inchangée
    public static void sendResponse(HttpExchange exchange, int code, String body) throws IOException {
        byte[] bytes = body != null ? body.getBytes() : new byte[0];
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, body != null ? bytes.length : -1);
        if (body != null) {
            exchange.getResponseBody().write(bytes);
        }
        exchange.getResponseBody().close();
    }
}