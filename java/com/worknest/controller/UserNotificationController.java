package com.worknest.controller;



import com.worknest.model.User;
import com.worknest.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user/notifications")
public class UserNotificationController {

    private final NotificationService notificationService;

    private User current(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    /** ✅ Mark as read */
    @PostMapping("/{id}/read")
    public String markAsRead(@PathVariable Long id, HttpSession session) {
        User me = current(session);
        if (me == null) return "redirect:/auth/login";

        notificationService.markAsRead(id);
        return "redirect:/user/dashboard";
    }

    /** ✅ Dismiss */
    @PostMapping("/{id}/dismiss")
    public String dismiss(@PathVariable Long id, HttpSession session) {
        User me = current(session);
        if (me == null) return "redirect:/auth/login";

        notificationService.deleteNotification(id);
        return "redirect:/user/dashboard";
    }
}
