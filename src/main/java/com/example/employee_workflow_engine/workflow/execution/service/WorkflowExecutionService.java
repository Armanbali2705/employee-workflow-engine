package com.example.employee_workflow_engine.workflow.execution.service;

import com.example.employee_workflow_engine.notification.entity.NotificationType;
import com.example.employee_workflow_engine.notification.service.NotificationService;
import com.example.employee_workflow_engine.user.Role;
import com.example.employee_workflow_engine.user.User;
import com.example.employee_workflow_engine.user.repository.UserRepository;
import com.example.employee_workflow_engine.workflow.entity.WorkflowStep;
import com.example.employee_workflow_engine.workflow.entity.WorkflowTemplate;
import com.example.employee_workflow_engine.workflow.repository.WorkflowTemplateRepository;
import com.example.employee_workflow_engine.workflow.execution.dto.*;
import com.example.employee_workflow_engine.workflow.execution.entity.*;
import com.example.employee_workflow_engine.workflow.execution.repository.*;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WorkflowExecutionService {

    private final WorkflowExecutionRepository executionRepository;
    private final WorkflowTemplateRepository templateRepository;
    private final UserRepository userRepository;
    private final WorkflowTaskRepository taskRepository;
    private final WorkflowAuditRepository auditRepository;
    private final NotificationService notificationService;

    public WorkflowExecutionService(
            WorkflowExecutionRepository executionRepository,
            WorkflowTemplateRepository templateRepository,
            UserRepository userRepository,
            WorkflowTaskRepository taskRepository,
            WorkflowAuditRepository auditRepository,
            NotificationService notificationService) {

        this.executionRepository = executionRepository;
        this.templateRepository = templateRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.auditRepository = auditRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public WorkflowExecutionResponse launchWorkflow(
            WorkflowExecutionRequest request, User startedBy) {

        WorkflowTemplate template = templateRepository.findById(request.templateId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workflow template not found"));

        if (!template.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Workflow template is inactive");
        }

        User employee = userRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found"));

        if (!employee.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot launch workflow for an inactive employee");
        }

        LocalDateTime now = LocalDateTime.now();

        WorkflowExecution execution = new WorkflowExecution();
        execution.setWorkflowTemplate(template);
        execution.setEmployee(employee);
        execution.setStartedBy(startedBy);

        for (WorkflowStep step : template.getSteps()) {
            WorkflowTask task = new WorkflowTask();
            task.setTitle(step.getTitle());
            task.setDescription(step.getDescription());
            task.setStepOrder(step.getStepOrder());
            task.setDueAt(now.plusDays(step.getDueDays()));
            task.setMandatory(step.isMandatory());

            execution.addTask(task);
        }

        WorkflowExecution saved = executionRepository.save(execution);

        recordAudit(
                saved, null, startedBy,
                "WORKFLOW_LAUNCHED",
                "Workflow launched for " + fullName(employee)
        );

        return mapToResponse(saved);
    }

    @Transactional
    public List<WorkflowExecutionResponse> getAllExecutions() {
        return executionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public WorkflowExecutionResponse getExecutionById(Long id) {
        WorkflowExecution execution = getExecution(id);
        return mapToResponse(execution);
    }

    @Transactional
    public WorkflowTaskResponse assignTask(
            Long taskId, AssignTaskRequest request, User currentUser) {

        WorkflowTask task = getTask(taskId);
        WorkflowExecution execution = task.getWorkflowExecution();

// Only ADMIN, HR and MANAGER can assign or reassign tasks
        if (!isPrivileged(currentUser)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only administrators, HR and managers can assign tasks");
        }

        ensureActive(execution);

        User assignee = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Assignee not found"));

        if (!assignee.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot assign a task to an inactive user");
        }

        String previousAssignee = task.getAssignedTo() == null
                ? "Unassigned"
                : fullName(task.getAssignedTo());

        task.setAssignedTo(assignee);
        WorkflowTask savedTask = taskRepository.save(task);

        recordAudit(
                execution,
                savedTask,
                currentUser,
                "TASK_REASSIGNED",
                previousAssignee + " → " + fullName(assignee)
        );

        notificationService.createNotification(
                assignee.getId(),
                "New task assigned",
                "You have been assigned the task: " + savedTask.getTitle(),
                NotificationType.TASK_ASSIGNED
        );

        return mapTaskToResponse(savedTask);
    }

    @Transactional
    public WorkflowTaskResponse updateTaskStatus(
            Long taskId,
            UpdateTaskStatusRequest request,
            User currentUser) {

        WorkflowTask task = getTask(taskId);
        WorkflowExecution execution = task.getWorkflowExecution();

        ensureActive(execution);

        boolean privileged = isPrivileged(currentUser);

        boolean assignedUser = task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(currentUser.getId());

        if (!privileged && !assignedUser) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to update this task");
        }

        WorkflowTaskStatus currentStatus = task.getStatus();
        WorkflowTaskStatus newStatus = request.status();

        if (currentStatus == WorkflowTaskStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Completed tasks cannot be changed");
        }

        if (newStatus == WorkflowTaskStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tasks cannot be moved back to PENDING");
        }

        if (currentStatus == WorkflowTaskStatus.PENDING
                && newStatus == WorkflowTaskStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Move the task to IN_PROGRESS before completing it");
        }

        if (newStatus == WorkflowTaskStatus.IN_PROGRESS) {
            validatePreviousSteps(task);
        }

        task.setStatus(newStatus);

        if (newStatus == WorkflowTaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
        }

        WorkflowTask savedTask = taskRepository.save(task);

        recordAudit(
                execution,
                savedTask,
                currentUser,
                "TASK_STATUS_CHANGED",
                currentStatus + " → " + newStatus
        );

        if (newStatus == WorkflowTaskStatus.COMPLETED) {

            notificationService.createNotification(
                    execution.getStartedBy().getId(),
                    "Task completed",
                    "The task '" + task.getTitle() + "' has been completed.",
                    NotificationType.TASK_COMPLETED
            );

            boolean allMandatoryTasksCompleted = execution.getTasks()
                    .stream()
                    .filter(WorkflowTask::isMandatory)
                    .allMatch(t ->
                            t.getStatus() == WorkflowTaskStatus.COMPLETED);

            if (allMandatoryTasksCompleted) {
                execution.setStatus(WorkflowExecutionStatus.COMPLETED);
                execution.setCompletedAt(LocalDateTime.now());

                recordAudit(
                        execution,
                        null,
                        currentUser,
                        "WORKFLOW_COMPLETED",
                        "All mandatory workflow tasks have been completed"
                );

                notificationService.createNotification(
                        execution.getStartedBy().getId(),
                        "Workflow completed",
                        "The workflow '" +
                                execution.getWorkflowTemplate().getName() +
                                "' has been completed successfully.",
                        NotificationType.WORKFLOW_COMPLETED
                );
            }
        }

        return mapTaskToResponse(savedTask);
    }

    @Transactional
    public WorkflowExecutionResponse cancelWorkflow(
            Long executionId, User currentUser) {

        if (!isPrivileged(currentUser)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to cancel workflows");
        }

        WorkflowExecution execution = getExecution(executionId);

        ensureActive(execution);

        execution.setStatus(WorkflowExecutionStatus.CANCELLED);
        execution.setCompletedAt(LocalDateTime.now());

        recordAudit(
                execution,
                null,
                currentUser,
                "WORKFLOW_CANCELLED",
                "Workflow cancelled by " + fullName(currentUser)
        );

        return mapToResponse(execution);
    }

    @Transactional
    public List<WorkflowAuditResponse> getExecutionHistory(Long executionId) {

        getExecution(executionId);

        return auditRepository
                .findByWorkflowExecutionIdOrderByCreatedAtDesc(executionId)
                .stream()
                .map(log -> new WorkflowAuditResponse(
                        log.getId(),
                        log.getWorkflowExecution().getId(),
                        log.getWorkflowTask() != null
                                ? log.getWorkflowTask().getId() : null,
                        fullName(log.getActor()),
                        log.getAction(),
                        log.getDetails(),
                        log.getCreatedAt()
                ))
                .toList();
    }

    private void validatePreviousSteps(WorkflowTask task) {

        WorkflowExecution execution = task.getWorkflowExecution();

        boolean previousMandatoryStepIncomplete = execution.getTasks()
                .stream()
                .filter(previous -> previous.isMandatory())
                .filter(previous ->
                        previous.getStepOrder() < task.getStepOrder())
                .anyMatch(previous ->
                        previous.getStatus() != WorkflowTaskStatus.COMPLETED);

        if (previousMandatoryStepIncomplete) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Complete all previous mandatory steps before starting this task");
        }
    }

    private void ensureActive(WorkflowExecution execution) {
        if (execution.getStatus() != WorkflowExecutionStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This workflow is no longer active");
        }
    }

    private boolean isPrivileged(User user) {
        return user.getRole() == Role.ADMIN
                || user.getRole() == Role.HR
                || user.getRole() == Role.MANAGER;
    }

    private WorkflowExecution getExecution(Long id) {
        return executionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Workflow execution not found"));
    }

    private WorkflowTask getTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found"));
    }

    private void recordAudit(
            WorkflowExecution execution,
            WorkflowTask task,
            User actor,
            String action,
            String details) {

        WorkflowAuditLog log = new WorkflowAuditLog();
        log.setWorkflowExecution(execution);
        log.setWorkflowTask(task);
        log.setActor(actor);
        log.setAction(action);
        log.setDetails(details);

        auditRepository.save(log);
    }

    private String fullName(User user) {
        return user.getFirstName() + " " + user.getLastName();
    }

    private WorkflowTaskResponse mapTaskToResponse(WorkflowTask task) {
        return new WorkflowTaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStepOrder(),
                task.getDueAt(),
                task.isMandatory(),
                task.getStatus(),
                task.getAssignedTo() != null
                        ? task.getAssignedTo().getId() : null,
                task.getCompletedAt()
        );
    }

    private WorkflowExecutionResponse mapToResponse(
            WorkflowExecution execution) {

        User employee = execution.getEmployee();
        User startedBy = execution.getStartedBy();

        List<WorkflowTaskResponse> tasks = execution.getTasks()
                .stream()
                .map(this::mapTaskToResponse)
                .toList();

        return new WorkflowExecutionResponse(
                execution.getId(),
                execution.getWorkflowTemplate().getId(),
                execution.getWorkflowTemplate().getName(),
                employee.getId(),
                fullName(employee),
                startedBy.getId(),
                execution.getStatus(),
                execution.getStartedAt(),
                execution.getCompletedAt(),
                tasks
        );
    }
}