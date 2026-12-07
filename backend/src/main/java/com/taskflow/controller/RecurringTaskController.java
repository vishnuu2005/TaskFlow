
package com.taskflow.controller;

import com.taskflow.dto.RecurringTaskRequest;
import com.taskflow.dto.RecurringTaskResponse;
import com.taskflow.service.RecurringTaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks/recurring")
public class RecurringTaskController {

    private final RecurringTaskService recurringTaskService;

    public RecurringTaskController(
            RecurringTaskService recurringTaskService) {

        this.recurringTaskService = recurringTaskService;
    }

    @PostMapping("/preview")
    public ResponseEntity<RecurringTaskResponse> previewSchedule(
            @Valid @RequestBody RecurringTaskRequest request) {

        RecurringTaskResponse response =
                recurringTaskService.previewSchedule(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<RecurringTaskResponse> createRecurringTasks(
            @Valid @RequestBody RecurringTaskRequest request) {

        RecurringTaskResponse response =
                recurringTaskService.createRecurringTasks(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/options")
    public ResponseEntity<Map<String, Object>> getOptions() {

        Map<String, Object> options = new LinkedHashMap<>();

        options.put(
                "frequencies",
                List.of(
                        "DAILY",
                        "WEEKLY",
                        "MONTHLY",
                        "YEARLY"
                )
        );

        options.put(
                "weekdays",
                List.of(
                        "MONDAY",
                        "TUESDAY",
                        "WEDNESDAY",
                        "THURSDAY",
                        "FRIDAY",
                        "SATURDAY",
                        "SUNDAY"
                )
        );

        options.put("minimumInterval", 1);
        options.put("maximumInterval", 365);
        options.put("maximumOccurrences", 100);
        options.put("maximumScheduleYears", 10);

        return ResponseEntity.ok(options);
    }
}
