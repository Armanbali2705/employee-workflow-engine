package com.example.employee_workflow_engine.notification.service;

import com.example.employee_workflow_engine.notification.dto.NotificationResponse;
import com.example.employee_workflow_engine.notification.entity.Notification;
import com.example.employee_workflow_engine.notification.entity.NotificationType;
import com.example.employee_workflow_engine.notification.repository.NotificationRepository;
import com.example.employee_workflow_engine.user.User;
import com.example.employee_workflow_engine.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public NotificationResponse createNotification(
            Long recipientId,
            String title,
            String message,
            NotificationType type
    ) {
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipient not found"
                ));

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);

        return mapToResponse(notificationRepository.save(notification));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(User currentUser) {
        return notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(currentUser.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(User currentUser) {
        return notificationRepository
                .countByRecipientIdAndReadFalse(currentUser.getId());
    }

    @Transactional
    public void markAsRead(Long notificationId, User currentUser) {
        Notification notification = getOwnedNotification(notificationId, currentUser);
        notification.setRead(true);
    }

    @Transactional
    public void markAllAsRead(User currentUser) {
        List<Notification> notifications = notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(currentUser.getId());

        notifications.forEach(notification -> notification.setRead(true));
    }

    private Notification getOwnedNotification(
            Long notificationId,
            User currentUser
    ) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification not found"
                ));

        if (!notification.getRecipient().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access another user's notification"
            );
        }

        return notification;
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}