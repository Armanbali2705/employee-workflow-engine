package com.example.employee_workflow_engine.workflow.execution.repository;

import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowAuditRepository
        extends JpaRepository<WorkflowAuditLog, Long> {

    List<WorkflowAuditLog>
    findByWorkflowExecutionIdOrderByCreatedAtDesc(Long executionId);
}