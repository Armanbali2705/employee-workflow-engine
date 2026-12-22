
package com.example.employee_workflow_engine.workflow.repository;

import com.example.employee_workflow_engine.workflow.entity.WorkflowTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowTemplateRepository
        extends JpaRepository<WorkflowTemplate, Long> {

    boolean existsByNameIgnoreCase(String name);
}
