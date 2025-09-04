package com.worknest.controller;


import com.worknest.model.*;
import com.worknest.service.TaskService;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.util.List;

public class AdminUtils {

    // DTO for dashboard rows
    public record TaskRow(Task task, User assignee, Group group) {}

    // ✅ Utility: Check if current user is ADMIN
    public static String checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/user/dashboard";
        }
        return null;
    }

    // ✅ Utility: filter tasks for dashboard
    public static List<Task> getFilteredTasks(String filter, TaskService taskService) {
        List<Task> tasks = switch (filter.toUpperCase()) {
            case "PENDING"     -> taskService.findByStatus(TaskStatus.PENDING);
            case "IN_PROGRESS" -> taskService.findByStatus(TaskStatus.IN_PROGRESS);
            case "COMPLETED"   -> taskService.findByStatus(TaskStatus.COMPLETED);
            case "DELAYED"     -> taskService.findDelayed(LocalDate.now());
            case "ALL"         -> taskService.findAll();
            default            -> taskService.findByStatus(TaskStatus.PENDING);
        };

        if (!"ALL".equalsIgnoreCase(filter)) {
            tasks.addAll(taskService.findAllGroupTasksForAdmin());
        }
        return tasks;
    }
}
