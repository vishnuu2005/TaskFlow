package com.taskflow.controller;

import com.taskflow.service.TaskAnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskAnalyticsControllerTest {

    @Mock private TaskAnalyticsService analyticsService;
    private TaskAnalyticsController controller;

    @BeforeEach
    void setUp() {
        controller = new TaskAnalyticsController(analyticsService);
    }

    @Test
    void getAnalytics_ReturnsAnalyticsPayload() {
        when(analyticsService.getAnalytics()).thenReturn(Map.of("overview", Map.of("totalTasks", 5L)));
        ResponseEntity<Map<String, Object>> res = controller.getAnalytics();
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertTrue(res.getBody().containsKey("overview"));
    }
}
