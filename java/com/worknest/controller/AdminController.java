package com.worknest.controller;

import com.worknest.model.*;
import com.worknest.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.worknest.model.TaskStatus;
import java.time.LocalDate;
import java.util.*;

import static com.worknest.controller.AdminUtils.*;

@Controller

@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final TaskService taskService;
    private final TaskCommentService commentService;
    public AdminController(UserService userService, TaskService taskService, TaskCommentService commentService,
			GroupService groupService) {
		super();
		this.userService = userService;
		this.taskService = taskService;
		this.commentService = commentService;
		this.groupService = groupService;
	}

	private final GroupService groupService;

    // ===================== Dashboard =====================
    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "ALL") String filter,
                            Model model,
                            HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;

        model.addAttribute("countPending", taskService.countByStatus(TaskStatus.PENDING));
        model.addAttribute("countInProgress", taskService.countByStatus(TaskStatus.IN_PROGRESS));
        model.addAttribute("countCompleted", taskService.countByStatus(TaskStatus.COMPLETED));
        model.addAttribute("countDelayed", taskService.countDelayed(LocalDate.now()));
        model.addAttribute("users", userService.findAll());

        List<Task> tasks = getFilteredTasks(filter, taskService);
        List<TaskRow> rows = tasks.stream()
                .map(t -> new TaskRow(t, t.getAssignee(), t.getGroup()))
                .toList();

        Map<Long, List<TaskComment>> commentsMap = new HashMap<>();
        tasks.forEach(t -> commentsMap.put(t.getId(), commentService.listByTask(t.getId())));

        model.addAttribute("rows", rows);
        model.addAttribute("taskCommentsMap", commentsMap);
        model.addAttribute("filter", filter.toUpperCase());
        model.addAttribute("today", LocalDate.now());
        return "admin-dashboard";
    }

    // ===================== Pages =====================
    @GetMapping("/add-task")
    public String showAddTask(Model model, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("users", userService.findAll());
        model.addAttribute("groups", groupService.findAll());
        return "admin-add-task";
    }

    @GetMapping("/manage-users")
    public String manageUsers(Model model, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("users", userService.findAll());
        return "admin-manage-users";
    }

    @GetMapping("/manage-groups")
    public String manageGroups(Model model, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("groups", groupService.findAll());
        model.addAttribute("users", userService.findAll());
        return "admin-manage-groups";
    }

    // ===================== User CRUD =====================
    @PostMapping("/users")
    public String addUser(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam String role,
                          Model model,
                          HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        try {
            userService.create(username, password, role);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("users", userService.findAll());
            return "admin-manage-users";
        }
        return "redirect:/admin/manage-users";
    }

    @PostMapping("/users/{id}/update")
    public String updateUser(@PathVariable Long id,
                             @RequestParam String username,
                             @RequestParam String role,
                             @RequestParam(required = false) String password,
                             Model model,
                             HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        try {
            userService.update(id, username, role);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("editUser", userService.getById(id));
            model.addAttribute("users", userService.findAll());
            return "admin-manage-users";
        }
        return "redirect:/admin/manage-users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        userService.delete(id);
        return "redirect:/admin/manage-users";
    }

    // ===================== Group CRUD =====================
    @PostMapping("/groups")
    public String addGroup(@RequestParam String name,
                           @RequestParam List<Long> memberIds,
                           Model model,
                           HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        try {
            groupService.createGroup(name, memberIds);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("groups", groupService.findAll());
            model.addAttribute("users", userService.findAll());
            return "admin-manage-groups";
        }
        return "redirect:/admin/manage-groups";
    }

    @PostMapping("/groups/{id}/update")
    public String updateGroup(@PathVariable Long id,
                              @RequestParam String name,
                              @RequestParam List<Long> memberIds,
                              Model model,
                              HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        try {
            groupService.delete(id);
            groupService.createGroup(name, memberIds);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("editGroup", groupService.getById(id));
            model.addAttribute("groups", groupService.findAll());
            model.addAttribute("users", userService.findAll());
            return "admin-manage-groups";
        }
        return "redirect:/admin/manage-groups";
    }

    @PostMapping("/groups/{id}/delete")
    public String deleteGroup(@PathVariable Long id, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        groupService.delete(id);
        return "redirect:/admin/manage-groups";
    }

    @PostMapping("/groups/auto")
    public String createGroupByRole(@RequestParam String role,
                                    @RequestParam String groupName,
                                    Model model,
                                    HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        try {
            groupService.createGroupByRole(role, groupName);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("groups", groupService.findAll());
            model.addAttribute("users", userService.findAll());
            return "admin-manage-groups";
        }
        return "redirect:/admin/manage-groups";
    }

    // ===================== Task CRUD =====================
    @PostMapping("/tasks")
    public String createTask(@RequestParam String title,
                             @RequestParam(required = false) String description,
                             @RequestParam(required = false) List<Long> assigneeIds,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                             HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        try {
            taskService.createIndividualTasks(title, description, assigneeIds, startDate, dueDate);
        } catch (IllegalArgumentException e) {
            return "redirect:/admin/add-task?error=" + e.getMessage();
        }
        return "redirect:/admin/add-task?success=TaskCreated";
    }

    @PostMapping("/tasks/group")
    public String createGroupTask(@RequestParam String title,
                                  @RequestParam(required = false) String description,
                                  @RequestParam Long groupId,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                                  HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        try {
            taskService.createGroupTask(title, description, groupId, startDate, dueDate);
        } catch (IllegalArgumentException e) {
            return "redirect:/admin/add-task?error=" + e.getMessage();
        }
        return "redirect:/admin/add-task?success=GroupTaskCreated";
    }

    @PostMapping("/tasks/{id}/reassign")
    public String reassignToMembers(@PathVariable Long id, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        taskService.reassignToGroupMembers(id);
        return "redirect:/admin/dashboard?success=TaskReassigned";
    }

    @PostMapping("/tasks/{id}/reassign/selected")
    public String reassignToSelected(@PathVariable Long id,
                                     @RequestParam List<Long> memberIds,
                                     HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        taskService.reassignToSelectedMembers(id, memberIds);
        return "redirect:/admin/dashboard?success=TaskReassignedToSelected";
    }

    @PostMapping("/tasks/{id}/update-status")
    public String adminUpdateStatus(@PathVariable Long id,
                                    @RequestParam TaskStatus status, // ✅ FIXED
                                    HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;

        taskService.updateStatus(id, status); // ✅ Now matches (Long, TaskStatus)
        return "redirect:/admin/dashboard?success=StatusUpdated";
    }

    @PostMapping("/tasks/{id}/freeze")
    public String toggleFreeze(@PathVariable Long id, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        taskService.toggleFreeze(id);
        return "redirect:/admin/tasks/" + id + "?success=FrozenStatusUpdated";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        taskService.delete(id);
        return "redirect:/admin/dashboard?success=TaskDeleted";
    }

    // ===================== Task Update =====================
    @GetMapping("/tasks/{id}/edit")
    public String showUpdateTask(@PathVariable Long id, Model model, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("task", taskService.getById(id));
        model.addAttribute("users", userService.findAll());
        return "admin-update-task";
    }

    @PostMapping("/tasks/{id}/update")
    public String adminUpdateTask(@PathVariable Long id,
                                  @RequestParam String title,
                                  @RequestParam String description,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                                  @RequestParam TaskStatus status,   // ✅ FIXED (was TaskComment)
                                  @RequestParam Long assigneeId,
                                  Model model,
                                  HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;

        try {
            taskService.updateTaskDetails(id, title, description, startDate, dueDate, status, assigneeId); // ✅ matches now
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("task", taskService.getById(id));
            model.addAttribute("users", userService.findAll());
            return "admin-update-task";
        }

        return "redirect:/admin/dashboard?success=TaskUpdated";
    }

    // ===================== Task Details =====================
    @GetMapping("/tasks/{id}")
    public String taskDetails(@PathVariable Long id, Model model, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) return redirect;
        Task task = taskService.getById(id);
        model.addAttribute("task", task);
        model.addAttribute("comments", commentService.listByTask(id));
        model.addAttribute("users", userService.findAll());
        model.addAttribute("today", LocalDate.now());

        if (task.getGroup() != null) {
            model.addAttribute("groupMembers", task.getGroup().getMembers());
        }
        return "admin-task-details";
    }
}
