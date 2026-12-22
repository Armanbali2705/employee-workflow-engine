
package com.example.employee_workflow_engine.workflow.dto;

import java.time.LocalDateTime;
import java.util.List;

public record WorkflowTemplateResponse(
        Long id,
        String name,
        String description,
        boolean active,
        LocalDateTime createdAt,
        List<StepResponse> steps
) {

    public record StepResponse(
            Long id,
            String title,
            String description,
            Integer stepOrder,
            Integer dueDays,
            boolean mandatory
    ) {}

}
