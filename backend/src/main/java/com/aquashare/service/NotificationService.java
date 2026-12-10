package com.aquashare.service;

import com.aquashare.entity.Apartment;
import com.aquashare.entity.Notification;
import com.aquashare.entity.User;
import com.aquashare.exception.ForbiddenException;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.NotificationRepository;
import com.aquashare.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository,
                               SimpMessagingTemplate messagingTemplate) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public Notification createAndSend(Long userId, Apartment apartment, String title, String message,
                                      String category, String severity, String eventKey) {
        if (eventKey != null && notificationRepository.existsByUserIdAndEventKeyAndCreatedAtAfter(
                userId, eventKey, Instant.now().minus(6, ChronoUnit.HOURS))) {
            return null;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for notification"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setApartment(apartment);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setCategory(category);
        notification.setSeverity(severity != null ? severity : "INFO");
        notification.setEventKey(eventKey);

        Notification saved = notificationRepository.save(notification);

        Map<String, Object> payload = Map.of(
                "id", saved.getId(),
                "title", saved.getTitle(),
                "message", saved.getMessage(),
                "category", saved.getCategory(),
                "severity", saved.getSeverity(),
                "read", saved.isRead(),
                "createdAt", saved.getCreatedAt().toString()
        );
        messagingTemplate.convertAndSendToUser(user.getEmail(), "/queue/notifications", payload);
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public Notification markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Cannot modify another user's notification");
        }
        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(Instant.now());
            notification = notificationRepository.save(notification);
        }
        return notification;
    }

    @Transactional
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllReadByUserId(userId, Instant.now());
    }
}
