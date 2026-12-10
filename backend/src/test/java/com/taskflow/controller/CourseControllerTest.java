package com.taskflow.controller;

import com.taskflow.dto.CourseRequest;
import com.taskflow.dto.CourseResponse;
import com.taskflow.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseControllerTest {

    @Mock private CourseService courseService;
    private CourseController controller;

    @BeforeEach
    void setUp() {
        controller = new CourseController(courseService);
    }

    @Test
    void getAllCourses_ReturnsOk() {
        when(courseService.getAllCourses(null)).thenReturn(Collections.emptyList());
        ResponseEntity<List<CourseResponse>> res = controller.getAllCourses(null);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void createCourse_ReturnsCreated() {
        CourseRequest req = new CourseRequest("Algorithms", "CS201", "Intro", 2L);
        CourseResponse resp = new CourseResponse(1L, "Algorithms", "CS201", "Intro", 2L, "Prof", "prof@taskflow.com", true, 0L, 0L, "2026-12-10", false);
        when(courseService.createCourse(req)).thenReturn(resp);

        ResponseEntity<CourseResponse> res = controller.createCourse(req);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        assertEquals("CS201", res.getBody().code());
    }
}
