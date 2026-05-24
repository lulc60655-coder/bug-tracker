package com.bugtracker;

import java.util.*;
import java.util.concurrent.*;

public class DataStore {
    private static final Map<Long, Bug> bugs = new ConcurrentHashMap<>();
    private static final Map<Long, User> users = new ConcurrentHashMap<>();
    private static final Map<Long, BugHistory> history = new ConcurrentHashMap<>();
    private static long bugCounter = 0;
    private static long userCounter = 0;
    private static long historyCounter = 0;
    
    public static void initialize() {
        User admin = new User("admin", "admin123", "admin@bugtracker.com", User.Role.ADMIN);
        admin.setId(++userCounter);
        users.put(admin.getId(), admin);
        
        User dev = new User("dev1", "dev123", "dev@bugtracker.com", User.Role.DEVELOPER);
        dev.setId(++userCounter);
        users.put(dev.getId(), dev);
        
        User mgr = new User("manager", "manager123", "manager@bugtracker.com", User.Role.MANAGER);
        mgr.setId(++userCounter);
        users.put(mgr.getId(), mgr);
        
        Bug bug1 = new Bug("Login fails", "Users can't login with correct password", "admin");
        bug1.setId(++bugCounter);
        bug1.setPriority(Bug.Priority.CRITICAL);
        bug1.setAssignedTo("dev1");
        bugs.put(bug1.getId(), bug1);
        
        Bug bug2 = new Bug("Improve UI", "Make dashboard more responsive", "admin");
        bug2.setId(++bugCounter);
        bug2.setStatus(Bug.Status.IN_PROGRESS);
        bugs.put(bug2.getId(), bug2);
    }
    
    public static Bug createBug(Bug bug) {
        bug.setId(++bugCounter);
        bugs.put(bug.getId(), bug);
        recordHistory(bug.getId(), "System", "STATUS", null, bug.getStatus().toString());
        return bug;
    }
    
    public static Bug getBug(long id) {
        return bugs.get(id);
    }
    
    public static List<Bug> getAllBugs() {
        return new ArrayList<>(bugs.values());
    }
    
    public static Bug updateBug(long id, Bug updated) {
        Bug existing = bugs.get(id);
        if (existing != null) {
            if (!existing.getStatus().equals(updated.getStatus())) {
                recordHistory(id, "System", "STATUS", existing.getStatus().toString(), updated.getStatus().toString());
            }
            if (!Objects.equals(existing.getAssignedTo(), updated.getAssignedTo())) {
                recordHistory(id, "System", "ASSIGNEE", existing.getAssignedTo(), updated.getAssignedTo());
            }
            if (!existing.getPriority().equals(updated.getPriority())) {
                recordHistory(id, "System", "PRIORITY", existing.getPriority().toString(), updated.getPriority().toString());
            }
            existing.setTitle(updated.getTitle());
            existing.setDescription(updated.getDescription());
            existing.setStatus(updated.getStatus());
            existing.setPriority(updated.getPriority());
            existing.setAssignedTo(updated.getAssignedTo());
            existing.setResolution(updated.getResolution());
            existing.setUpdatedAt(java.time.LocalDateTime.now());
        }
        return existing;
    }
    
    public static void deleteBug(long id) {
        bugs.remove(id);
    }
    
    public static User createUser(User user) {
        user.setId(++userCounter);
        users.put(user.getId(), user);
        return user;
    }
    
    public static User getUserByUsername(String username) {
        return users.values().stream().filter(u -> u.getUsername().equals(username)).findFirst().orElse(null);
    }
    
    public static List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }
    
    public static User updateUser(long id, User updated) {
        User existing = users.get(id);
        if (existing != null) {
            existing.setEmail(updated.getEmail());
            existing.setRole(updated.getRole());
            existing.setEnabled(updated.isEnabled());
        }
        return existing;
    }
    
    public static void deleteUser(long id) {
        users.remove(id);
    }
    
    public static void recordHistory(long bugId, String changedBy, String fieldName, String oldValue, String newValue) {
        BugHistory entry = new BugHistory(bugId, changedBy, fieldName, oldValue, newValue);
        entry.setId(++historyCounter);
        history.put(entry.getId(), entry);
    }
    
    public static List<BugHistory> getBugHistory(long bugId) {
        List<BugHistory> result = new ArrayList<>();
        for (BugHistory h : history.values()) {
            if (h.getBugId() == bugId) result.add(h);
        }
        return result;
    }
    
    public static Map<String, Integer> getDashboardStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", bugs.size());
        stats.put("open", (int) bugs.values().stream().filter(b -> b.getStatus() == Bug.Status.OPEN).count());
        stats.put("inProgress", (int) bugs.values().stream().filter(b -> b.getStatus() == Bug.Status.IN_PROGRESS).count());
        stats.put("resolved", (int) bugs.values().stream().filter(b -> b.getStatus() == Bug.Status.RESOLVED).count());
        stats.put("users", users.size());
        return stats;
    }
}