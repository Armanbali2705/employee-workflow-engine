
package com.example.employee_workflow_engine.workflow.execution.dto;

import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowExecutionStatus;
import java.time.LocalDateTime;
import java.util.List;

public record WorkflowExecutionResponse(
        Long id,
        Long templateId,
        String templateName,
        Long employeeId,
        String employeeName,
        Long startedById,
        WorkflowExecutionStatus status,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        List<WorkflowTaskResponse> tasks
) {}
