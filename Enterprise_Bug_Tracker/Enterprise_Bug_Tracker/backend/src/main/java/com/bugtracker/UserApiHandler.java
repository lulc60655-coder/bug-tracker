package com.bugtracker;

import com.sun.net.httpserver.*;
import com.google.gson.*;
import java.io.*;
import java.util.*;

public class UserApiHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        
        try {
            if (method.equals("GET")) handleGet(exchange, path);
            else if (method.equals("POST")) handlePost(exchange);
            else if (method.equals("PUT")) handlePut(exchange, path);
            else if (method.equals("DELETE")) handleDelete(exchange, path);
            else sendError(exchange, 405, "Method not allowed");
        } catch (Exception e) {
            sendError(exchange, 500, e.getMessage());
        }
    }
    
    private void handleGet(HttpExchange exchange, String path) throws IOException {
        if (path.equals("/api/users")) {
            JsonArray arr = new JsonArray();
            for (User u : DataStore.getAllUsers()) arr.add(userToJson(u));
            sendJson(exchange, arr);
        } else {
            String[] parts = path.split("/");
            if (parts.length >= 4) {
                long id = Long.parseLong(parts[3]);
                User user = DataStore.getAllUsers().stream().filter(u -> u.getId() == id).findFirst().orElse(null);
                if (user != null) sendJson(exchange, userToJson(user));
                else sendError(exchange, 404, "User not found");
            }
        }
    }
    
    private void handlePost(HttpExchange exchange) throws IOException {
        String body = readBody(exchange);
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        User user = new User(json.get("username").getAsString(), json.get("password").getAsString(), json.get("email").getAsString(), User.Role.DEVELOPER);
        DataStore.createUser(user);
        sendJson(exchange, userToJson(user));
    }
    
    private void handlePut(HttpExchange exchange, String path) throws IOException {
        String[] parts = path.split("/");
        long id = Long.parseLong(parts[3]);
        String body = readBody(exchange);
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        User user = DataStore.getAllUsers().stream().filter(u -> u.getId() == id).findFirst().orElse(null);
        if (user != null) {
            User updated = new User(user.getUsername(), user.getPassword(), json.get("email").getAsString(), User.Role.valueOf(json.get("role").getAsString()));
            updated.setId(id);
            updated.setEnabled(json.get("enabled").getAsBoolean());
            DataStore.updateUser(id, updated);
            sendJson(exchange, userToJson(DataStore.getAllUsers().stream().filter(u -> u.getId() == id).findFirst().orElse(null)));
        } else sendError(exchange, 404, "User not found");
    }
    
    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        String[] parts = path.split("/");
        long id = Long.parseLong(parts[3]);
        DataStore.deleteUser(id);
        sendJson(exchange, new JsonObject().addProperty("success", true));
    }
    
    private JsonObject userToJson(User u) {
        JsonObject json = new JsonObject();
        json.addProperty("id", u.getId());
        json.addProperty("username", u.getUsername());
        json.addProperty("email", u.getEmail());
        json.addProperty("role", u.getRole().toString());
        json.addProperty("enabled", u.isEnabled());
        return json;
    }
    
    private void sendJson(HttpExchange exchange, Object element) throws IOException {
        String response = element.toString();
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.getBytes().length);
        exchange.getResponseBody().write(response.getBytes());
        exchange.close();
    }
    
    private void sendError(HttpExchange exchange, int code, String message) throws IOException {
        JsonObject json = new JsonObject();
        json.addProperty("error", message);
        String response = json.toString();
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, response.getBytes().length);
        exchange.getResponseBody().write(response.getBytes());
        exchange.close();
    }
    
    private String readBody(HttpExchange exchange) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }
}