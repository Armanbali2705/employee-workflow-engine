
package com.example.employee_workflow_engine.automation.config;

import com.example.employee_workflow_engine.automation.job.OverdueTaskJob;
import com.example.employee_workflow_engine.automation.job.TaskReminderJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OverdueTaskSchedulerConfig {

    // Overdue task job
    @Bean
    public JobDetail overdueTaskJobDetail() {
        return JobBuilder.newJob(OverdueTaskJob.class)
                .withIdentity("overdueTaskJob", "automation")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger overdueTaskTrigger(
            @Qualifier("overdueTaskJobDetail") JobDetail jobDetail
    ) {
        return TriggerBuilder.newTrigger()
                .forJob(jobDetail)
                .withIdentity("overdueTaskTrigger", "automation")
                .withSchedule(
                        CronScheduleBuilder.cronSchedule("0 0/15 * * * ?")
                )
                .build();
    }

    // Upcoming task reminder job
    @Bean
    public JobDetail taskReminderJobDetail() {
        return JobBuilder.newJob(TaskReminderJob.class)
                .withIdentity("taskReminderJob", "automation")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger taskReminderTrigger(
            @Qualifier("taskReminderJobDetail") JobDetail jobDetail
    ) {
        return TriggerBuilder.newTrigger()
                .forJob(jobDetail)
                .withIdentity("taskReminderTrigger", "automation")
                .withSchedule(
                        CronScheduleBuilder.cronSchedule("0 0/15 * * * ?")
                )
                .build();
    }
}
