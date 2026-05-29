package com.example.todoapp.controller;

import com.example.todoapp.dto.CreateTaskDto;
import com.example.todoapp.dto.ErrorDto;
import com.example.todoapp.dto.UpdateTaskDto;
import com.example.todoapp.model.Task;
import com.example.todoapp.service.TaskService;
import com.example.todoapp.util.JsonUtils;
import com.sun.net.httpserver.HttpExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.example.todoapp.Application.sendResponse;
import static java.nio.charset.StandardCharsets.UTF_8;

public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    // Route /tasks/{id}
    private static final Pattern ID_PATH = Pattern.compile("^/tasks/([0-9]+)$");

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    public void handle(HttpExchange exchange) throws IOException {
        try {
            route(exchange);
        } catch (Exception e) {

            log.error(
                    "Erreur inattendue sur {} {}",
                    exchange.getRequestMethod(),
                    exchange.getRequestURI().getPath(),
                    e
            );

            ErrorDto error = new ErrorDto(
                    null,
                    "Erreur interne du serveur."
            );

            sendResponse(
                    exchange,
                    500,
                    JsonUtils.serialize(error)
            );
        }
    }

    private void route(HttpExchange exchange) throws Exception {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        /*
         * =========================================================
         * GET /tasks/count
         * =========================================================
         */
        if ("GET".equals(method) && "/tasks/count".equals(path)) {

            sendResponse(
                    exchange,
                    200,
                    JsonUtils.serialize(service.count())
            );

            return;
        }

        Matcher m = ID_PATH.matcher(path);

        /*
         * =========================================================
         * POST /tasks
         * =========================================================
         */
        if ("POST".equals(method) && "/tasks".equals(path)) {

            String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    UTF_8
            );

            CreateTaskDto dto = JsonUtils.deserialize(
                    body,
                    CreateTaskDto.class
            );

            List<ErrorDto> errors = service.validate(dto);

            if (!errors.isEmpty()) {

                sendResponse(
                        exchange,
                        400,
                        JsonUtils.serialize(errors)
                );

                return;
            }

            Task created = service.create(dto);

            exchange.getResponseHeaders().add(
                    "Location",
                    "/tasks/" + created.id()
            );

            sendResponse(
                    exchange,
                    201,
                    JsonUtils.serialize(created)
            );

            return;
        }

        /*
         * =========================================================
         * GET /tasks
         * =========================================================
         */
        if ("GET".equals(method) && "/tasks".equals(path)) {

            String query = exchange.getRequestURI().getQuery();

            boolean todoOnly =
                    query != null &&
                            query.contains("todo-only=true");

            List<Task> tasks = service.findAll(todoOnly);

            if (tasks.isEmpty()) {

                sendResponse(
                        exchange,
                        204,
                        null
                );

            } else {

                sendResponse(
                        exchange,
                        200,
                        JsonUtils.serialize(tasks)
                );
            }

            return;
        }

        /*
         * =========================================================
         * DELETE /tasks
         * =========================================================
         */
        if ("DELETE".equals(method) && "/tasks".equals(path)) {

            service.deleteAll();

            sendResponse(
                    exchange,
                    204,
                    null
            );

            return;
        }

        /*
         * =========================================================
         * /tasks/{id}
         * =========================================================
         */
        if (m.matches()) {

            int id = Integer.parseInt(m.group(1));

            switch (method) {

                /*
                 * GET /tasks/{id}
                 */
                case "GET" -> {

                    Optional<Task> task = service.findById(id);

                    if (task.isPresent()) {

                        sendResponse(
                                exchange,
                                200,
                                JsonUtils.serialize(task.get())
                        );

                    } else {

                        sendResponse(
                                exchange,
                                404,
                                null
                        );
                    }
                }

                /*
                 * PUT /tasks/{id}
                 */
                case "PUT" -> {

                    String body = new String(
                            exchange.getRequestBody().readAllBytes(),
                            UTF_8
                    );

                    UpdateTaskDto dto = JsonUtils.deserialize(
                            body,
                            UpdateTaskDto.class
                    );

                    List<ErrorDto> errors = service.validate(dto);

                    if (!errors.isEmpty()) {

                        sendResponse(
                                exchange,
                                400,
                                JsonUtils.serialize(errors)
                        );

                        return;
                    }

                    boolean updated = service.update(id, dto);

                    sendResponse(
                            exchange,
                            updated ? 204 : 404,
                            null
                    );
                }

                /*
                 * DELETE /tasks/{id}
                 */
                case "DELETE" -> {

                    boolean deleted = service.deleteById(id);

                    sendResponse(
                            exchange,
                            deleted ? 204 : 404,
                            null
                    );
                }

                /*
                 * Méthode non autorisée
                 */
                default -> sendResponse(
                        exchange,
                        405,
                        null
                );
            }

            return;
        }

        /*
         * =========================================================
         * Route inconnue
         * =========================================================
         */
        sendResponse(
                exchange,
                404,
                null
        );
    }
}