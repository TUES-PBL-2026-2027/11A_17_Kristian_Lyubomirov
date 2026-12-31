package com.lynk.backend.service;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.Notification;
import com.lynk.backend.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
@Service
public class NotificationService {
    private final NotificationRepository notifications;
    public NotificationService(NotificationRepository notifications) { this.notifications = notifications; }
    @Transactional(readOnly = true) public List<Notification> list(UUID userId) { return notifications.findByUserIdOrderByCreatedAtDesc(userId); }
    @Transactional public Notification markRead(UUID userId, UUID notificationId) {
        Notification notification = notifications.findById(notificationId).orElseThrow(() -> DomainException.notFound("Notification not found"));
        if (!notification.getUserId().equals(userId)) throw DomainException.forbidden("This notification belongs to another user");
        notification.markRead(); return notification;
    }
}
