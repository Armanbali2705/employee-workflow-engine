package com.example.employee_workflow_engine.notification.dto;

import com.example.employee_workflow_engine.notification.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String title,
        String message,
        NotificationType type,
        boolean read,
        LocalDateTime createdAt
) {}