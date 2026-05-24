package com.bugtracker;

import com.sun.net.httpserver.*;
import com.google.gson.*;
import java.io.*;
import java.util.*;

public class BugApiHandler implements HttpHandler {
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
        if (path.equals("/api/bugs")) {
            List<Bug> bugs = DataStore.getAllBugs();
            JsonArray arr = new JsonArray();
            for (Bug b : bugs) arr.add(bugToJson(b));
            sendJson(exchange, arr);
        } else {
            String[] parts = path.split("/");
            if (parts.length >= 4) {
                long id = Long.parseLong(parts[3]);
                Bug bug = DataStore.getBug(id);
                if (bug != null) {
                    JsonObject json = bugToJson(bug);
                    JsonArray history = new JsonArray();
                    for (BugHistory h : DataStore.getBugHistory(id)) {
                        history.add(historyToJson(h));
                    }
                    json.add("history", history);
                    sendJson(exchange, json);
                } else sendError(exchange, 404, "Bug not found");
            } else sendError(exchange, 400, "Invalid request");
        }
    }
    
    private void handlePost(HttpExchange exchange) throws IOException {
        String body = readBody(exchange);
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        Bug bug = new Bug(json.get("title").getAsString(), json.get("description").getAsString(), "user");
        DataStore.createBug(bug);
        sendJson(exchange, bugToJson(bug));
    }
    
    private void handlePut(HttpExchange exchange, String path) throws IOException {
        String[] parts = path.split("/");
        long id = Long.parseLong(parts[3]);
        String body = readBody(exchange);
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        Bug bug = DataStore.getBug(id);
        if (bug != null) {
            Bug updated = new Bug(json.get("title").getAsString(), json.get("description").getAsString(), "user");
            updated.setId(id);
            updated.setStatus(Bug.Status.valueOf(json.get("status").getAsString()));
            updated.setPriority(Bug.Priority.valueOf(json.get("priority").getAsString()));
            updated.setAssignedTo(json.has("assignedTo") ? json.get("assignedTo").getAsString() : null);
            updated.setResolution(json.has("resolution") ? json.get("resolution").getAsString() : null);
            DataStore.updateBug(id, updated);
            sendJson(exchange, bugToJson(DataStore.getBug(id)));
        } else sendError(exchange, 404, "Bug not found");
    }
    
    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        String[] parts = path.split("/");
        long id = Long.parseLong(parts[3]);
        DataStore.deleteBug(id);
        sendJson(exchange, new JsonObject().addProperty("success", true));
    }
    
    private JsonObject bugToJson(Bug b) {
        JsonObject json = new JsonObject();
        json.addProperty("id", b.getId());
        json.addProperty("title", b.getTitle());
        json.addProperty("description", b.getDescription());
        json.addProperty("status", b.getStatus().toString());
        json.addProperty("priority", b.getPriority().toString());
        json.addProperty("assignedTo", b.getAssignedTo());
        json.addProperty("createdBy", b.getCreatedBy());
        json.addProperty("resolution", b.getResolution());
        return json;
    }
    
    private JsonObject historyToJson(BugHistory h) {
        JsonObject json = new JsonObject();
        json.addProperty("id", h.getId());
        json.addProperty("fieldName", h.getFieldName());
        json.addProperty("oldValue", h.getOldValue());
        json.addProperty("newValue", h.getNewValue());
        json.addProperty("changedBy", h.getChangedBy());
        json.addProperty("timestamp", h.getTimestamp());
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