
package com.example.employee_workflow_engine.workflow.controller;

import com.example.employee_workflow_engine.workflow.dto.*;
import com.example.employee_workflow_engine.workflow.service.WorkflowTemplateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflow-templates")
public class WorkflowTemplateController {

    private final WorkflowTemplateService service;

    public WorkflowTemplateController(WorkflowTemplateService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkflowTemplateResponse create(
            @Valid @RequestBody WorkflowTemplateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<WorkflowTemplateResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public WorkflowTemplateResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        service.deactivate(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
