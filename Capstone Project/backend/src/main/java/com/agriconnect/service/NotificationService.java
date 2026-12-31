package com.agriconnect.service;

import com.agriconnect.common.PageResponse;
import com.agriconnect.entity.Notification;
import com.agriconnect.entity.User;
import com.agriconnect.entity.enums.NotificationType;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.repository.NotificationRepository;
import com.agriconnect.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Notification create(User user,
                               NotificationType type,
                               String title,
                               String message,
                               String referenceType,
                               Long referenceId) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReferenceType(referenceType);
        notification.setReferenceId(referenceId);
        notification.setRead(false);
        return notificationRepository.save(notification);
    }

    @Transactional
    public void createForUserId(Long userId,
                                NotificationType type,
                                String title,
                                String message,
                                String referenceType,
                                Long referenceId) {
        userRepository.findById(userId)
                .ifPresent(user -> create(user, type, title, message, referenceType, referenceId));
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> getMyNotifications(Long userId, Pageable pageable) {
        Page<Notification> page = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponse.from(page, this::toMap);
    }

    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public Map<String, Object> markRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(Instant.now());
            notificationRepository.save(notification);
        }
        return toMap(notification);
    }

    @Transactional
    public int markAllRead(Long userId) {
        return notificationRepository.markAllRead(userId, Instant.now());
    }

    private Map<String, Object> toMap(Notification n) {
        return Map.of(
                "id", n.getId(),
                "type", n.getType().name(),
                "title", n.getTitle(),
                "message", n.getMessage(),
                "referenceType", n.getReferenceType() == null ? "" : n.getReferenceType(),
                "referenceId", n.getReferenceId() == null ? 0L : n.getReferenceId(),
                "read", n.isRead(),
                "createdAt", n.getCreatedAt().toString()
        );
    }
}
