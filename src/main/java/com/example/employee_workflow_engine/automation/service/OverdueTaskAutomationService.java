
package com.example.employee_workflow_engine.automation.service;

import com.example.employee_workflow_engine.notification.entity.NotificationType;
import com.example.employee_workflow_engine.notification.service.NotificationService;
import com.example.employee_workflow_engine.user.User;
import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowTask;
import com.example.employee_workflow_engine.workflow.execution.entity.WorkflowTaskStatus;
import com.example.employee_workflow_engine.workflow.execution.repository.WorkflowTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OverdueTaskAutomationService {

    private final WorkflowTaskRepository taskRepository;
    private final NotificationService notificationService;

    public OverdueTaskAutomationService(
            WorkflowTaskRepository taskRepository,
            NotificationService notificationService
    ) {
        this.taskRepository = taskRepository;
        this.notificationService = notificationService;
    }

    // Process tasks that have passed their deadlines
    @Transactional
    public int processOverdueTasks() {

        LocalDateTime now = LocalDateTime.now();

        List<WorkflowTask> tasks =
                taskRepository.findByDueAtBeforeAndStatusNotAndOverdueNotifiedAtIsNull(
                        now,
                        WorkflowTaskStatus.COMPLETED
                );

        for (WorkflowTask task : tasks) {

            User recipient = task.getAssignedTo() != null
                    ? task.getAssignedTo()
                    : task.getWorkflowExecution().getStartedBy();

            notificationService.createNotification(
                    recipient.getId(),
                    "Task overdue",
                    "The task '" + task.getTitle()
                            + "' has passed its deadline.",
                    NotificationType.TASK_OVERDUE
            );

            task.setOverdueNotifiedAt(now);
        }

        taskRepository.saveAll(tasks);

        return tasks.size();
    }

    // Process tasks due within the next 24 hours
    @Transactional
    public int processUpcomingTaskReminders() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next24Hours = now.plusHours(24);

        List<WorkflowTask> tasks =
                taskRepository.findByDueAtBetweenAndStatusNotAndReminderNotifiedAtIsNull(
                        now,
                        next24Hours,
                        WorkflowTaskStatus.COMPLETED
                );

        for (WorkflowTask task : tasks) {

            User recipient = task.getAssignedTo() != null
                    ? task.getAssignedTo()
                    : task.getWorkflowExecution().getStartedBy();

            notificationService.createNotification(
                    recipient.getId(),
                    "Task deadline approaching",
                    "The task '" + task.getTitle()
                            + "' is due within the next 24 hours.",
                    NotificationType.TASK_REMINDER
            );

            task.setReminderNotifiedAt(now);
        }

        taskRepository.saveAll(tasks);

        return tasks.size();
    }
}
