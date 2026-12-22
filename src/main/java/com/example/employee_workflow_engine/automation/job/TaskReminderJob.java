
package com.example.employee_workflow_engine.automation.job;

import com.example.employee_workflow_engine.automation.service.OverdueTaskAutomationService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

public class TaskReminderJob implements Job {

    @Autowired
    private OverdueTaskAutomationService automationService;

    @Override
    public void execute(JobExecutionContext context)
            throws JobExecutionException {

        try {
            int processed =
                    automationService.processUpcomingTaskReminders();

            System.out.println(
                    "Task reminder automation completed. Reminders sent: "
                            + processed
            );

        } catch (Exception exception) {
            throw new JobExecutionException(
                    "Failed to process task reminders",
                    exception
            );
        }
    }
}
