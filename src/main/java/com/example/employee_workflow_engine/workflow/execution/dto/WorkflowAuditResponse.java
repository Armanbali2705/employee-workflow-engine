package com.example.employee_workflow_engine.workflow.execution.dto;

import java.time.LocalDateTime;

public record WorkflowAuditResponse(
        Long id,
        Long executionId,
        Long taskId,
        String actorName,
        String action,
        String details,
        LocalDateTime createdAt
) {
}