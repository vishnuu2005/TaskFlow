package com.taskflow.controller;

import com.taskflow.service.CalendarService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalendarControllerTest {

    @Mock private CalendarService calendarService;
    private CalendarController controller;

    @BeforeEach
    void setUp() {
        controller = new CalendarController(calendarService);
    }

    @Test
    void getCalendarEvents_ReturnsServiceEvents() {
        when(calendarService.getCalendarEvents("2026-12-01", "2026-12-31"))
                .thenReturn(List.of(Map.of("id", "task-1", "title", "Exam")));

        ResponseEntity<List<Map<String, Object>>> res = controller.getCalendarEvents("2026-12-01", "2026-12-31");
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(1, res.getBody().size());
    }
}
