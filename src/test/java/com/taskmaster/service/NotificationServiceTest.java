package com.taskmaster.service;

import com.taskmaster.dto.NotificationResponse;
import com.taskmaster.entity.Notification;
import com.taskmaster.entity.NotificationType;
import com.taskmaster.entity.User;
import com.taskmaster.repository.NotificationRepository;
import com.taskmaster.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SimpMessagingTemplate messagingTemplate;
    @Mock
    private SseNotificationChannel sseChannel;

    private NotificationService notificationService;

    private User recipient;
    private Notification notification;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(
                notificationRepository, userRepository, messagingTemplate, sseChannel);
        recipient = new User("recipient", "rec@test.com", "hash", "Recipient User");
        recipient.setId(1L);

        notification = new Notification(recipient, "Task Assigned", "You were assigned task #10", NotificationType.TASK_ASSIGNED, 10L);
        notification.setId(100L);
    }

    @Nested
    @DisplayName("sendNotification")
    class SendNotificationTests {

        @Test
        @DisplayName("saves notification and dispatches via WebSocket template")
        void sendNotification_Success() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(recipient));
            when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

            notificationService.sendNotification(1L, "Task Assigned", "You were assigned task #10", NotificationType.TASK_ASSIGNED, 10L);

            verify(notificationRepository).save(any(Notification.class));
            verify(messagingTemplate).convertAndSend(eq("/topic/notifications/1"), any(NotificationResponse.class));
        }
    }

    @Nested
    @DisplayName("markAsRead")
    class MarkAsReadTests {

        @Test
        @DisplayName("marks recipient notification as read")
        void markAsRead_Success() {
            when(notificationRepository.findById(100L)).thenReturn(Optional.of(notification));
            when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

            NotificationResponse response = notificationService.markAsRead(100L, 1L);

            assertThat(response).isNotNull();
            assertThat(notification.isRead()).isTrue();
            verify(notificationRepository).save(notification);
        }
    }
}
