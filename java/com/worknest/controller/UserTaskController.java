package com.worknest.controller;

import com.worknest.model.Group;
import com.worknest.model.Task;
import com.worknest.model.TaskStatus;
import com.worknest.model.User;
import com.worknest.service.TaskCommentService;
import com.worknest.service.TaskService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller

@RequestMapping("/user/tasks")
public class UserTaskController {

    private final TaskService taskService;
    public UserTaskController(TaskService taskService, TaskCommentService commentService) {
		super();
		this.taskService = taskService;
		this.commentService = commentService;
	}

	private final TaskCommentService commentService;

    private User current(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    /** ✅ View task */
    @GetMapping("/{id}")
    public String viewTask(@PathVariable Long id, Model model, HttpSession session) {
        User me = current(session);
        if (me == null) return "redirect:/auth/login";

        Task task = taskService.getById(id);
        if (!canAccess(task, me)) return "redirect:/user/dashboard";

        model.addAttribute("task", task);
        model.addAttribute("comments", commentService.listByTask(id));
        model.addAttribute("today", LocalDate.now());

        if (task.getGroup() != null) {
            List<User> groupMembers = task.getGroup().getMembers().stream()
                    .filter(member -> !member.getId().equals(me.getId()))
                    .collect(Collectors.toList());
            model.addAttribute("groupMembers", groupMembers);
        }

        return "user-task-details";
    }

    /** ✅ Update status */
    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam TaskStatus status, HttpSession session) {
        User me = current(session);
        if (me == null) return "redirect:/auth/login";

        Task task = taskService.getById(id);
        if (!canAccess(task, me)) return "redirect:/user/dashboard";
        if (task.isFrozen()) return "redirect:/user/tasks/" + id + "?error=TaskFrozen";

        if (status == TaskStatus.PENDING || status == TaskStatus.IN_PROGRESS || status == TaskStatus.COMPLETED) {
            taskService.updateStatus(id, status);
        }
        return "redirect:/user/tasks/" + id;
    }

    /** ✅ Add comment */
    @PostMapping("/{id}/comments")
    public String addComment(@PathVariable Long id, @RequestParam String content, HttpSession session) {
        User me = current(session);
        if (me == null) return "redirect:/auth/login";

        Task task = taskService.getById(id);
        if (!canAccess(task, me)) return "redirect:/user/dashboard";
        if (task.isFrozen()) return "redirect:/user/tasks/" + id + "?error=TaskFrozen";

        commentService.add(id, me.getId(), content);
        return "redirect:/user/tasks/" + id;
    }

    /** ✅ Reassign */
    @PostMapping("/{id}/reassign")
    public String reassignTask(@PathVariable Long id, @RequestParam Long newAssigneeId, HttpSession session) {
        User me = current(session);
        if (me == null) return "redirect:/auth/login";

        Task task = taskService.getById(id);
        if (!canAccess(task, me)) return "redirect:/user/dashboard";
        if (task.isFrozen()) return "redirect:/user/tasks/" + id + "?error=TaskFrozen";

        if (task.getGroup() == null) return "redirect:/user/tasks/" + id + "?error=NotGroupTask";

        boolean isNewAssigneeInGroup = task.getGroup().getMembers().stream()
                .anyMatch(member -> member.getId().equals(newAssigneeId));
        if (!isNewAssigneeInGroup) return "redirect:/user/tasks/" + id + "?error=InvalidAssignee";

        taskService.updateTaskDetails(id, null, null, null, null, null, newAssigneeId);
        return "redirect:/user/tasks/" + id + "?success=Reassigned";
    }

    // --- Utility ---
    private boolean canAccess(Task task, User user) {
        return task.getAssignee() != null && task.getAssignee().getId().equals(user.getId()) ||
                (task.getGroup() != null && task.getGroup().getMembers().stream()
                        .anyMatch(member -> member.getId().equals(user.getId())));
    }
}
