package com.aquashare.controller;

import com.aquashare.entity.Notification;
import com.aquashare.security.SecurityUtils;
import com.aquashare.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    public record NotificationDto(
            Long id,
            Long apartmentId,
            String title,
            String message,
            String category,
            String severity,
            boolean read,
            Instant readAt,
            Instant createdAt
    ) {}

    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    public NotificationController(NotificationService notificationService, SecurityUtils securityUtils) {
        this.notificationService = notificationService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public ResponseEntity<Page<NotificationDto>> getNotifications(Pageable pageable) {
        Long userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(notificationService.getUserNotifications(userId, pageable).map(this::toDto));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        return ResponseEntity.ok(Map.of("unreadCount", notificationService.getUnreadCount(securityUtils.getCurrentUserId())));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationDto> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(notificationService.markAsRead(id, securityUtils.getCurrentUserId())));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Map<String, Integer>> markAllRead() {
        int count = notificationService.markAllAsRead(securityUtils.getCurrentUserId());
        return ResponseEntity.ok(Map.of("markedRead", count));
    }

    private NotificationDto toDto(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getApartment() != null ? n.getApartment().getId() : null,
                n.getTitle(),
                n.getMessage(),
                n.getCategory(),
                n.getSeverity(),
                n.isRead(),
                n.getReadAt(),
                n.getCreatedAt()
        );
    }
}
