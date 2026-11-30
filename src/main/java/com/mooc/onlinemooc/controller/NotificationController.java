package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Notification;
import com.mooc.onlinemooc.service.NotificationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Get all notifications
    @GetMapping
    public ResponseEntity<List<Notification>> getAllNotifications() {
        return ResponseEntity.ok(
                notificationService.getAllNotifications());
    }

    // Get notification by ID
    @GetMapping("/{id}")
    public ResponseEntity<Notification> getNotificationById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                notificationService.getNotificationById(id));
    }

    // Get all notifications of a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getNotificationsByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                notificationService.getNotificationsByUser(userId));
    }

    // Get unread notifications of a user
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(userId));
    }

    // Create a notification
    @PostMapping
    public ResponseEntity<Notification> createNotification(
            @RequestBody Notification notification) {
        Notification createdNotification =
                notificationService.createNotification(notification);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdNotification);
    }

    // Update a notification
    @PutMapping("/{id}")
    public ResponseEntity<Notification> updateNotification(
            @PathVariable Long id,
            @RequestBody Notification notification) {
        return ResponseEntity.ok(
                notificationService.updateNotification(
                        id, notification));
    }

    // Mark a notification as read
    @PutMapping("/{id}/read")
    public ResponseEntity<Notification> markRead(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                notificationService.markRead(id));
    }

    // Delete a notification
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }
}
