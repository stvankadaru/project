package com.worknest.repository;

import com.worknest.model.Notification;
import com.worknest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientAndReadFalse(User recipient);
    List<Notification> findByRecipient(User recipient);
}