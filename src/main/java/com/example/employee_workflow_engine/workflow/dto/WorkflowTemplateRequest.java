
package com.example.employee_workflow_engine.workflow.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record WorkflowTemplateRequest(
        @NotBlank
        @Size(max = 150)
        String name,

        @Size(max = 1000)
        String description,

        @NotEmpty
        List<@Valid StepRequest> steps
) {
    public record StepRequest(
            @NotBlank @Size(max = 150)
            String title,

            @Size(max = 1000)
            String description,

            @NotNull @Min(1)
            Integer stepOrder,

            @NotNull @Min(1)
            Integer dueDays,

            boolean mandatory
    ) {}
}
