package com.taskmaster.service;

import com.taskmaster.dto.NotificationResponse;
import com.taskmaster.entity.Notification;
import com.taskmaster.entity.NotificationType;
import com.taskmaster.entity.User;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.repository.NotificationRepository;
import com.taskmaster.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.stream.Collectors;

/**
 * NotificationService handles notification persistence and real-time delivery.
 *
 * Delivery channels:
 *  - WebSocket (STOMP) → /topic/notifications/{userId}
 *  - Server-Sent Events (SSE) → long-lived HTTP stream
 *
 * Triggered by other services when tasks are assigned, updated, or commented on.
 */
@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final SseNotificationChannel sseChannel;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository,
                               SimpMessagingTemplate messagingTemplate,
                               SseNotificationChannel sseChannel) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
        this.sseChannel = sseChannel;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SEND NOTIFICATION (used by other services)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Creates a notification, persists it, and pushes it via WebSocket + SSE.
     *
     * @param recipientId  the user to notify
     * @param title        short notification title
     * @param message      detailed message body
     * @param type         notification type (TASK_ASSIGNED, TASK_UPDATED, COMMENT_ADDED)
     * @param referenceId  the related entity ID (e.g. taskId)
     */
    public void sendNotification(Long recipientId, String title, String message,
                                 NotificationType type, Long referenceId) {
        User recipient = userRepository.findById(recipientId).orElse(null);
        if (recipient == null) return; // silently skip if user not found

        Notification notification = new Notification(recipient, title, message, type, referenceId);
        Notification saved = notificationRepository.save(notification);

        NotificationResponse response = new NotificationResponse(saved);

        // Push via WebSocket (STOMP)
        messagingTemplate.convertAndSend(
                "/topic/notifications/" + recipientId, response);

        sseChannel.publish(recipientId, response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ NOTIFICATIONS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns all notifications for the authenticated user, newest first.
     */
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsForUser(Long userId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Returns the count of unread notifications for a user.
     */
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByRecipientIdAndIsReadFalse(userId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MARK AS READ
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Marks a single notification as read.
     */
    public NotificationResponse markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification", "id", notificationId));

        if (!notification.getRecipient().getId().equals(userId)) {
            throw new com.taskmaster.exception.UnauthorizedAccessException(
                    "You cannot modify notifications that belong to another user");
        }

        notification.setRead(true);
        Notification saved = notificationRepository.save(notification);
        return new NotificationResponse(saved);
    }

    /**
     * Marks all notifications as read for the given user.
     */
    public void markAllAsRead(Long userId) {
        List<Notification> notifications = notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(userId);
        for (Notification n : notifications) {
            if (!n.isRead()) {
                n.setRead(true);
            }
        }
        notificationRepository.saveAll(notifications);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SSE SUBSCRIPTION
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Creates and registers an SSE emitter for the given user.
     * The emitter stays open for 30 minutes and is cleaned up on timeout/completion/error.
     */
    public SseEmitter subscribe(Long userId) {
        return sseChannel.subscribe(userId);
    }
}
