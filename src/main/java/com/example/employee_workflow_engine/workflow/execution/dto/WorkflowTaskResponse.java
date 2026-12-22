
package com.example.employee_workflow_engine.workflow.execution.dto;

import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowTaskStatus;
import java.time.LocalDateTime;

public record WorkflowTaskResponse(
        Long id,
        String title,
        String description,
        Integer stepOrder,
        LocalDateTime dueAt,
        boolean mandatory,
        WorkflowTaskStatus status,
        Long assignedToId,
        LocalDateTime completedAt
) {}
