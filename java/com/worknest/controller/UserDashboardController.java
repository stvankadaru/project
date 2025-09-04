package com.worknest.controller;



import com.worknest.model.Task;
import com.worknest.model.TaskStatus;
import com.worknest.model.User;
import com.worknest.service.NotificationService;
import com.worknest.service.TaskCommentService;
import com.worknest.service.TaskService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserDashboardController {

    private final TaskService taskService;
    private final TaskCommentService commentService;
    private final NotificationService notificationService;

    private User current(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    /** ✅ Dashboard: list tasks + stats + notifications */
    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        User me = current(session);
        if (me == null) return "redirect:/auth/login";

        List<Task> myTasks = taskService.findByAssignee(me.getId());
        List<Task> groupTasks = taskService.findByGroupMember(me.getId());

        Set<Task> combined = new LinkedHashSet<>(myTasks);
        combined.addAll(groupTasks);
        List<Task> allTasks = new ArrayList<>(combined);

        Map<Long, List<?>> taskComments = allTasks.stream()
                .collect(Collectors.toMap(Task::getId, t -> commentService.listByTask(t.getId())));

        model.addAttribute("me", me);
        model.addAttribute("tasks", allTasks);
        model.addAttribute("taskComments", taskComments);
        model.addAttribute("today", LocalDate.now());

        model.addAttribute("countPending", countByStatus(allTasks, TaskStatus.PENDING));
        model.addAttribute("countInProgress", countByStatus(allTasks, TaskStatus.IN_PROGRESS));
        model.addAttribute("countCompleted", countByStatus(allTasks, TaskStatus.COMPLETED));
        model.addAttribute("countDelayed", countDelayed(allTasks));

        model.addAttribute("notifications", notificationService.getUnreadNotifications(me));
        return "user-dashboard";
    }

    // --- Utility methods ---
    private long countByStatus(List<Task> tasks, TaskStatus status) {
        return tasks.stream().filter(t -> t.getStatus() == status).count();
    }

    private long countDelayed(List<Task> tasks) {
        LocalDate today = LocalDate.now();
        return tasks.stream()
                .filter(t -> t.getStatus() != TaskStatus.COMPLETED &&
                        t.getDueDate() != null &&
                        t.getDueDate().isBefore(today))
                .count();
    }
}
