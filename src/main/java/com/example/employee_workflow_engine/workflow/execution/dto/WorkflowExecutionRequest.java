
package com.example.employee_workflow_engine.workflow.execution.dto;

import jakarta.validation.constraints.NotNull;

public record WorkflowExecutionRequest(
        @NotNull Long templateId,
        @NotNull Long employeeId
) {}
