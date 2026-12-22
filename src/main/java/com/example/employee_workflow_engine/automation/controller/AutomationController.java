
package com.example.employee_workflow_engine.automation.controller;

import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/automation")
public class AutomationController {

    private final Scheduler scheduler;

    public AutomationController(Scheduler scheduler) {
        this.scheduler = scheduler;
    }

    @PostMapping("/overdue/trigger")
    public ResponseEntity<Map<String, String>> triggerOverdueJob()
            throws Exception {

        scheduler.triggerJob(
                JobKey.jobKey("overdueTaskJob", "automation")
        );

        return ResponseEntity.accepted().body(
                Map.of("message", "Overdue task job triggered successfully")
        );
    }

    @PostMapping("/reminders/trigger")
    public ResponseEntity<Map<String, String>> triggerReminderJob()
            throws Exception {

        scheduler.triggerJob(
                JobKey.jobKey("taskReminderJob", "automation")
        );

        return ResponseEntity.accepted().body(
                Map.of("message", "Task reminder job triggered successfully")
        );
    }
}
