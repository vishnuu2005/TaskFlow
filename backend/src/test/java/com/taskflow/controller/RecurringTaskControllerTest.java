package com.taskflow.controller;

import com.taskflow.dto.RecurringTaskRequest;
import com.taskflow.dto.RecurringTaskResponse;
import com.taskflow.service.RecurringTaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecurringTaskControllerTest {

    @Mock private RecurringTaskService recurringTaskService;
    private RecurringTaskController controller;

    @BeforeEach
    void setUp() {
        controller = new RecurringTaskController(recurringTaskService);
    }

    @Test
    void getOptions_ReturnsFrequencies() {
        ResponseEntity<Map<String, Object>> res = controller.getOptions();
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertTrue(res.getBody().containsKey("frequencies"));
    }

    @Test
    void createRecurringTasks_ReturnsCreated() {
        RecurringTaskRequest req = new RecurringTaskRequest("Standup", "Daily", "MEDIUM", "Work", LocalDate.now(), null, "DAILY", 1, 3, null, null);
        RecurringTaskResponse resp = new RecurringTaskResponse("Standup", "DAILY", 1, 3, LocalDate.now(), LocalDate.now().plusDays(2), List.of(LocalDate.now()), Collections.emptyList(), "Created");
        when(recurringTaskService.createRecurringTasks(req)).thenReturn(resp);

        ResponseEntity<RecurringTaskResponse> res = controller.createRecurringTasks(req);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        assertEquals("Standup", res.getBody().title());
    }
}
