package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Notification;

import java.util.List;

public interface NotificationService {

    Notification getNotificationById(Long id);

    List<Notification> getAllNotifications();

    List<Notification> getNotificationsByUser(Long userId);

    List<Notification> getUnreadNotifications(Long userId);

    Notification createNotification(Notification notification);

    Notification updateNotification(
            Long id,
            Notification updatedNotification);

    Notification markRead(Long id);

    void deleteNotification(Long id);
}
