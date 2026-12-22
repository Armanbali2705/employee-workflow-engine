
package com.example.employee_workflow_engine.workflow.execution.repository;

import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowExecution;
import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowExecutionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowExecutionRepository
        extends JpaRepository<WorkflowExecution, Long> {

    List<WorkflowExecution> findByEmployeeId(Long employeeId);

    List<WorkflowExecution> findByStatus(WorkflowExecutionStatus status);
}
