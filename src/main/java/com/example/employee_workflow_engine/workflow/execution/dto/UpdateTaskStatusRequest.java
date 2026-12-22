
package com.example.employee_workflow_engine.workflow.execution.dto;

import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowTaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(
        @NotNull WorkflowTaskStatus status
) {}
