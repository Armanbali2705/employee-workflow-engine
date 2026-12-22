
package com.example.employee_workflow_engine.automation.job;

import com.example.employee_workflow_engine.automation.service.OverdueTaskAutomationService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

public class OverdueTaskJob implements Job {

    @Autowired
    private OverdueTaskAutomationService automationService;

    @Override
    public void execute(JobExecutionContext context)
            throws JobExecutionException {

        try {

            int processed = automationService.processOverdueTasks();

            System.out.println(
                    "Overdue task automation completed. Notifications sent: "
                            + processed
            );

        } catch (Exception exception) {

            throw new JobExecutionException(
                    "Failed to process overdue tasks",
                    exception
            );
        }
    }
}
