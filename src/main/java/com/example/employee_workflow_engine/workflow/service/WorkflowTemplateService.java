
package com.example.employee_workflow_engine.workflow.service;

import com.example.employee_workflow_engine.workflow.dto.*;
import com.example.employee_workflow_engine.workflow.entity.*;
import com.example.employee_workflow_engine.workflow.repository.WorkflowTemplateRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class WorkflowTemplateService {

    private final WorkflowTemplateRepository repository;

    public WorkflowTemplateService(WorkflowTemplateRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public WorkflowTemplateResponse create(WorkflowTemplateRequest request) {

        if (repository.existsByNameIgnoreCase(request.name().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Template name already exists"
            );
        }

        WorkflowTemplate template = new WorkflowTemplate();
        template.setName(request.name().trim());
        template.setDescription(request.description());

        request.steps().forEach(stepRequest -> {
            WorkflowStep step = new WorkflowStep();
            step.setTitle(stepRequest.title());
            step.setDescription(stepRequest.description());
            step.setStepOrder(stepRequest.stepOrder());
            step.setDueDays(stepRequest.dueDays());
            step.setMandatory(stepRequest.mandatory());

            template.addStep(step);
        });

        return mapToResponse(repository.save(template));
    }

    @Transactional(readOnly = true)
    public List<WorkflowTemplateResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkflowTemplateResponse getById(Long id) {
        return mapToResponse(findTemplate(id));
    }

    @Transactional
    public void deactivate(Long id) {
        WorkflowTemplate template = findTemplate(id);
        template.setActive(false);
        repository.save(template);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findTemplate(id));
    }

    private WorkflowTemplate findTemplate(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workflow template not found"
                ));
    }

    private WorkflowTemplateResponse mapToResponse(
            WorkflowTemplate template) {

        List<WorkflowTemplateResponse.StepResponse> steps =
                template.getSteps().stream()
                        .map(step -> new WorkflowTemplateResponse.StepResponse(
                                step.getId(),
                                step.getTitle(),
                                step.getDescription(),
                                step.getStepOrder(),
                                step.getDueDays(),
                                step.isMandatory()
                        ))
                        .toList();

        return new WorkflowTemplateResponse(
                template.getId(),
                template.getName(),
                template.getDescription(),
                template.isActive(),
                template.getCreatedAt(),
                steps
        );
    }
}
