package com.taskflow.controller;

import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock private TaskService taskService;
    private TaskController controller;

    @BeforeEach
    void setUp() {
        controller = new TaskController(taskService);
    }

    @Test
    void createTask_Returns201() {
        TaskRequest req = new TaskRequest("Write tests", "Unit tests", "HIGH", LocalDate.now().plusDays(1));
        TaskResponse expected = new TaskResponse(1L, "Write tests", "Unit tests", false, "HIGH", LocalDate.now().plusDays(1));
        when(taskService.createTask(req)).thenReturn(expected);

        ResponseEntity<TaskResponse> res = controller.createTask(req);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        assertEquals("Write tests", res.getBody().title());
    }

    @Test
    void getAllTasks_WithoutFilters_CallsGetAllTasks() {
        when(taskService.getAllTasks()).thenReturn(Collections.emptyList());
        ResponseEntity<List<TaskResponse>> res = controller.getAllTasks(null, null, null, null, null);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertTrue(res.getBody().isEmpty());
    }
}
