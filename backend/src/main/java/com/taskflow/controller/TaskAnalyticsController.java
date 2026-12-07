
package com.taskflow.controller;

import com.taskflow.service.TaskAnalyticsService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/tasks/analytics")
public class TaskAnalyticsController {

    private final TaskAnalyticsService taskAnalyticsService;

    public TaskAnalyticsController(
            TaskAnalyticsService taskAnalyticsService) {

        this.taskAnalyticsService = taskAnalyticsService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAnalytics() {

        Map<String, Object> analytics =
                taskAnalyticsService.getAnalytics();

        return ResponseEntity.ok(analytics);
    }
}
