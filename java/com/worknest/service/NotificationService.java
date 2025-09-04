package com.worknest.service;



import com.worknest.model.Notification;
import com.worknest.model.User;
import com.worknest.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepo;

    public NotificationService(NotificationRepository notificationRepo) {
        this.notificationRepo = notificationRepo;
    }

    /** Create and save a notification */
    public Notification createNotification(String message, User recipient) {
        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setRecipient(recipient);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false);

        return notificationRepo.save(notification);
    }

    /** Get unread notifications */
    public List<Notification> getUnreadNotifications(User recipient) {
        return notificationRepo.findByRecipientAndReadFalse(recipient);
    }

    /** Get all notifications */
    public List<Notification> getAllNotifications(User recipient) {
        return notificationRepo.findByRecipient(recipient);
    }

    /** Mark notification as read */
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepo.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        notificationRepo.save(notification);
    }

    /** Delete notification */
    public void deleteNotification(Long notificationId) {
        notificationRepo.deleteById(notificationId);
    }
}
