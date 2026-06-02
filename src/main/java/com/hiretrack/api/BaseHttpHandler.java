package com.hiretrack.api;

import com.hiretrack.api.dto.ApiResponse;
import com.hiretrack.api.dto.JsonUtil;
import com.hiretrack.exception.DatabaseException;
import com.hiretrack.exception.ResourceNotFoundException;
import com.hiretrack.exception.ValidationException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public abstract class BaseHttpHandler implements HttpHandler {

    protected void sendJson(HttpExchange exchange, int statusCode, Object body) throws IOException {
        byte[] bytes = JsonUtil.toJson(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    protected void sendOk(HttpExchange exchange, Object data) throws IOException {
        sendJson(exchange, 200, ApiResponse.ok(data));
    }

    protected void sendError(HttpExchange exchange, int code, String message) throws IOException {
        sendJson(exchange, code, ApiResponse.fail(message));
    }

    protected String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    protected void handleException(HttpExchange exchange, Exception e) throws IOException {
        if (e instanceof ValidationException ve) {
            sendError(exchange, 400, ve.getMessage());
        } else if (e instanceof ResourceNotFoundException rnfe) {
            sendError(exchange, 404, rnfe.getMessage());
        } else if (e instanceof IllegalArgumentException iae) {
            sendError(exchange, 400, iae.getMessage());
        } else if (e instanceof DatabaseException de) {
            sendError(exchange, 503, de.getMessage());
        } else {
            sendError(exchange, 500, "Internal server error: " + e.getMessage());
        }
    }

    protected static Map<String, String> queryParams(String rawQuery) {
        java.util.HashMap<String, String> map = new java.util.HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return map;
        }
        for (String pair : rawQuery.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], java.net.URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }
}
