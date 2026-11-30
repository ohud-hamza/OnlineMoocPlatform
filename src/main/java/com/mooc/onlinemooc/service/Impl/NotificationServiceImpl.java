package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Notification;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.NotificationRepository;
import com.mooc.onlinemooc.service.NotificationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Notification not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByUser(Long userId) {
        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository
                .findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(
                        userId);
    }

    @Override
    public Notification createNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    @Override
    public Notification updateNotification(
            Long id,
            Notification updatedNotification) {
        Notification existingNotification =
                getNotificationById(id);

        existingNotification.setTitle(
                updatedNotification.getTitle());
        existingNotification.setMessage(
                updatedNotification.getMessage());

        if (updatedNotification.getNotificationType() != null) {
            existingNotification.setNotificationType(
                    updatedNotification.getNotificationType());
        }

        return notificationRepository.save(existingNotification);
    }

    @Override
    public Notification markRead(Long id) {
        Notification existingNotification =
                getNotificationById(id);

        if (existingNotification.getReadAt() == null) {
            existingNotification.setReadAt(LocalDateTime.now());
        }

        return notificationRepository.save(existingNotification);
    }

    @Override
    public void deleteNotification(Long id) {
        Notification notification = getNotificationById(id);
        notificationRepository.delete(notification);
    }
}
