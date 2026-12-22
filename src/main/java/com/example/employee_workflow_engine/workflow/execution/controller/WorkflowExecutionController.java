package com.example.employee_workflow_engine.workflow.execution.controller;

import com.example.employee_workflow_engine.user.User;
import com.example.employee_workflow_engine.workflow.execution.dto.*;
import com.example.employee_workflow_engine.workflow.execution.service.WorkflowExecutionService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflow-executions")
public class WorkflowExecutionController {

    private final WorkflowExecutionService executionService;

    public WorkflowExecutionController(
            WorkflowExecutionService executionService) {
        this.executionService = executionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkflowExecutionResponse launchWorkflow(
            @Valid @RequestBody WorkflowExecutionRequest request,
            @AuthenticationPrincipal User currentUser) {

        return executionService.launchWorkflow(request, currentUser);
    }

    @GetMapping
    public List<WorkflowExecutionResponse> getAllExecutions() {
        return executionService.getAllExecutions();
    }

    @GetMapping("/{id}")
    public WorkflowExecutionResponse getExecutionById(
            @PathVariable Long id) {
        return executionService.getExecutionById(id);
    }

    @PatchMapping("/tasks/{taskId}/assign")
    public WorkflowTaskResponse assignTask(
            @PathVariable Long taskId,
            @Valid @RequestBody AssignTaskRequest request,
            @AuthenticationPrincipal User currentUser) {

        return executionService.assignTask(taskId, request, currentUser);
    }

    @PatchMapping("/tasks/{taskId}/status")
    public WorkflowTaskResponse updateTaskStatus(
            @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskStatusRequest request,
            @AuthenticationPrincipal User currentUser) {

        return executionService.updateTaskStatus(
                taskId, request, currentUser);
    }

    @PatchMapping("/{id}/cancel")
    public WorkflowExecutionResponse cancelWorkflow(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {

        return executionService.cancelWorkflow(id, currentUser);
    }

    @GetMapping("/{id}/history")
    public List<WorkflowAuditResponse> getExecutionHistory(
            @PathVariable Long id) {

        return executionService.getExecutionHistory(id);
    }
}