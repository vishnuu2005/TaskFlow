package com.taskflow.service;

import com.taskflow.dto.TaskResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskAnalyticsServiceTest {

    @Mock private TaskService taskService;
    private TaskAnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new TaskAnalyticsService(taskService);
    }

    @Test
    void getAnalytics_EmptyTasks_ReturnsZeroCompletionRate() {
        when(taskService.getAllTasks()).thenReturn(Collections.emptyList());

        Map<String, Object> result = analyticsService.getAnalytics();
        @SuppressWarnings("unchecked")
        Map<String, Object> overview = (Map<String, Object>) result.get("overview");

        assertEquals(0L, overview.get("totalTasks"));
        assertEquals(0L, overview.get("completedTasks"));
    }

    @Test
    void getAnalytics_MixedTasks_CalculatesOverviewAccurately() {
        TaskResponse t1 = new TaskResponse(1L, "T1", "D1", true, "HIGH", LocalDate.now());
        TaskResponse t2 = new TaskResponse(2L, "T2", "D2", false, "LOW", LocalDate.now().plusDays(2), "Work", "IN_PROGRESS", LocalDateTime.now(), Collections.emptyList());

        when(taskService.getAllTasks()).thenReturn(List.of(t1, t2));

        Map<String, Object> result = analyticsService.getAnalytics();
        @SuppressWarnings("unchecked")
        Map<String, Object> overview = (Map<String, Object>) result.get("overview");

        assertEquals(2L, overview.get("totalTasks"));
        assertEquals(1L, overview.get("completedTasks"));
        assertEquals(1L, overview.get("inProgressTasks"));
    }
}
