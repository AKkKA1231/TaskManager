package com.taskmaster.controller;

import com.taskmaster.dto.ApiResponse;
import com.taskmaster.dto.NotificationResponse;
import com.taskmaster.security.UserPrincipal;
import com.taskmaster.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * NotificationController handles notification retrieval, read status updates,
 * and Server-Sent Events (SSE) subscription for real-time delivery.
 *
 * Endpoints:
 *   GET   /api/v1/notifications               — get all notifications
 *   PATCH /api/v1/notifications/{id}/read      — mark one as read
 *   PATCH /api/v1/notifications/read-all       — mark all as read
 *   GET   /api/v1/notifications/subscribe      — SSE stream (real-time)
 */
@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notifications", description = "Real-time notifications via REST, WebSocket, and SSE")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get all notifications for the current user")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<NotificationResponse> notifications =
                notificationService.getNotificationsForUser(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved", notifications));
    }

    @PatchMapping("/{id}/read")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Mark a single notification as read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        NotificationResponse notification =
                notificationService.markAsRead(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read", notification));
    }

    @PatchMapping("/read-all")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Mark all notifications as read")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        notificationService.markAllAsRead(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read"));
    }

    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Subscribe to real-time notifications via SSE")
    public SseEmitter subscribe(@AuthenticationPrincipal UserPrincipal currentUser) {
        return notificationService.subscribe(currentUser.getId());
    }
}
