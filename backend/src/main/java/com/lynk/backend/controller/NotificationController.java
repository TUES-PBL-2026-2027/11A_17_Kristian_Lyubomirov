package com.lynk.backend.controller;
import com.lynk.backend.model.Notification;
import com.lynk.backend.service.AuthContext;
import com.lynk.backend.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
@RestController @RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;
    private final AuthContext auth;
    public NotificationController(NotificationService notifications, AuthContext auth) { this.notifications = notifications; this.auth = auth; }
    @GetMapping public List<Notification> list(HttpServletRequest request) { return notifications.list(auth.requireUser(request)); }
    @PutMapping("/{id}/read") public Notification markRead(@PathVariable UUID id, HttpServletRequest request) { return notifications.markRead(auth.requireUser(request), id); }
}
