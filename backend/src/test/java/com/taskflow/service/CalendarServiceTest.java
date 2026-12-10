package com.taskflow.service;

import com.taskflow.entity.*;
import com.taskflow.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalendarServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private AssignmentRepository assignmentRepository;
    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private AssignmentSubmissionRepository submissionRepository;
    @Mock private UserRepository userRepository;

    private CalendarService calendarService;
    private User student;

    @BeforeEach
    void setUp() {
        calendarService = new CalendarService(
                taskRepository, assignmentRepository, enrollmentRepository, submissionRepository, userRepository
        );
        student = new User();
        student.setId(1L);
        student.setName("Student");
        student.setEmail("student@taskflow.com");
        student.setRole(Role.STUDENT);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("student@taskflow.com", "pass", Collections.emptyList())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCalendarEvents_ReturnsTasksAndAssignmentsForStudent() {
        Task task = new Task();
        task.setId(10L);
        task.setTitle("Read Chapter 1");
        task.setDueDate(LocalDate.of(2026, 12, 15));
        task.setPriority("HIGH");
        task.setCategory("Study");
        task.setUser(student);

        Course course = new Course("Algorithms", "CS201", "Desc", student);
        course.setId(3L);
        Enrollment enrollment = new Enrollment(course, student);

        Assignment assignment = new Assignment("Lab 1", "Solve", LocalDate.of(2026, 12, 16), "MEDIUM", 100, null, course);
        assignment.setId(20L);

        when(userRepository.findByEmail("student@taskflow.com")).thenReturn(Optional.of(student));
        when(taskRepository.findByUser_IdAndDueDateBetween(eq(1L), any(), any())).thenReturn(List.of(task));
        when(enrollmentRepository.findByStudent_Id(1L)).thenReturn(List.of(enrollment));
        when(assignmentRepository.findUpcomingForCourses(eq(List.of(3L)), any(), any())).thenReturn(List.of(assignment));
        when(submissionRepository.existsByAssignment_IdAndStudent_Id(20L, 1L)).thenReturn(false);

        List<Map<String, Object>> events = calendarService.getCalendarEvents("2026-12-01", "2026-12-31");

        assertEquals(2, events.size());
        assertEquals("TASK", events.get(0).get("type"));
        assertEquals("ASSIGNMENT", events.get(1).get("type"));
        assertEquals(false, events.get(1).get("completed"));
    }
}
