
package com.example.employee_workflow_engine.workflow.execution.repository;

import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowTask;
import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowTaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowTask;
import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowTaskStatus;

import java.util.List;

public interface WorkflowTaskRepository
        extends JpaRepository<WorkflowTask, Long> {

    List<WorkflowTask> findByAssignedToId(Long userId);

    List<WorkflowTask> findByWorkflowExecutionId(Long executionId);

    List<WorkflowTask> findByStatus(WorkflowTaskStatus status);

    List<WorkflowTask> findByDueAtBeforeAndStatusNotAndOverdueNotifiedAtIsNull(
            LocalDateTime dueAt,
            WorkflowTaskStatus status
    );

    List<WorkflowTask> findByDueAtBetweenAndStatusNotAndReminderNotifiedAtIsNull(
            LocalDateTime start,
            LocalDateTime end,
            WorkflowTaskStatus status
    );
}
