
package com.example.employee_workflow_engine.user.dto;

import com.example.employee_workflow_engine.user.Role;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        Role role,
        boolean active,
        LocalDateTime createdAt
) {}
