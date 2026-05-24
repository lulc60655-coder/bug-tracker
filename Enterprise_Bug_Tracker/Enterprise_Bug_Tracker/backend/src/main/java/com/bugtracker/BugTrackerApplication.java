
package com.bugtracker;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;

public class BugTrackerApplication {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        DataStore.initialize();
        
        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/login", new LoginApiHandler());
        server.createContext("/api/bugs", new BugApiHandler());
        server.createContext("/api/users", new UserApiHandler());
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("✓ Bug Tracker Server running on http://localhost:8080");
        System.out.println("✓ Access the dashboard at http://localhost:8080/dashboard.html");
