package com.bugtracker;

import com.sun.net.httpserver.*;
import com.google.gson.*;
import java.io.*;
import java.util.*;

public class LoginApiHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        
        try {
            JsonObject json = JsonParser.parseString(sb.toString()).getAsJsonObject();
            String username = json.get("username").getAsString();
            String password = json.get("password").getAsString();
            
            User user = DataStore.getUserByUsername(username);
            if (user != null && user.getPassword().equals(password)) {
                JsonObject response = new JsonObject();
                response.addProperty("success", true);
                response.addProperty("id", user.getId());
                response.addProperty("username", user.getUsername());
                response.addProperty("email", user.getEmail());
                response.addProperty("role", user.getRole().toString());
                response.addProperty("token", Base64.getEncoder().encodeToString((username + ":" + System.currentTimeMillis()).getBytes()));
                sendJson(exchange, response);
            } else {
                sendError(exchange, 401, "Invalid credentials");
            }
        } catch (Exception e) {
            sendError(exchange, 400, "Invalid request");
        }
    }
    
    private void sendJson(HttpExchange exchange, JsonObject json) throws IOException {
        String response = json.toString();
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
}