package com.taskflow.controller;

import com.taskflow.dto.AssignmentRequest;
import com.taskflow.dto.AssignmentResponse;
import com.taskflow.service.AssignmentService;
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
class AssignmentControllerTest {

    @Mock private AssignmentService assignmentService;
    private AssignmentController controller;

    @BeforeEach
    void setUp() {
        controller = new AssignmentController(assignmentService);
    }

    @Test
    void getCourseAssignments_ReturnsOk() {
        when(assignmentService.getCourseAssignments(1L)).thenReturn(Collections.emptyList());
        ResponseEntity<List<AssignmentResponse>> res = controller.getCourseAssignments(1L);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void createAssignment_ReturnsCreated() {
        AssignmentRequest req = new AssignmentRequest("HW1", "Solve", LocalDate.now().plusDays(5), "HIGH", 100, null);
        AssignmentResponse resp = new AssignmentResponse(1L, "HW1", "Solve", LocalDate.now().plusDays(5), "HIGH", 100, null, 1L, "CS101", "CS101", "Prof", null, null, null, null, null, 0L, 0L);
        when(assignmentService.createAssignment(1L, req)).thenReturn(resp);

        ResponseEntity<AssignmentResponse> res = controller.createAssignment(1L, req);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        assertEquals("HW1", res.getBody().title());
    }
}
