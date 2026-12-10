package com.taskflow.service;

import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import com.taskflow.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private AssignmentRepository assignmentRepository;
    @Mock private AssignmentSubmissionRepository submissionRepository;
    @Mock private TaskRepository taskRepository;
    @Mock private AnnouncementRepository announcementRepository;

    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        dashboardService = new DashboardService(
                userRepository, courseRepository, enrollmentRepository,
                assignmentRepository, submissionRepository, taskRepository, announcementRepository
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getAdminDashboard_NonAdmin_ThrowsForbidden() {
        User student = new User();
        student.setId(2L);
        student.setEmail("student@taskflow.com");
        student.setRole(Role.STUDENT);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("student@taskflow.com", "pass", Collections.emptyList())
        );
        when(userRepository.findByEmail("student@taskflow.com")).thenReturn(Optional.of(student));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                dashboardService.getAdminDashboard()
        );
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void getAdminDashboard_Admin_ReturnsSummaryMetrics() {
        User admin = new User();
        admin.setId(1L);
        admin.setEmail("admin@taskflow.com");
        admin.setRole(Role.ADMIN);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin@taskflow.com", "pass", Collections.emptyList())
        );
        when(userRepository.findByEmail("admin@taskflow.com")).thenReturn(Optional.of(admin));
        when(userRepository.count()).thenReturn(5L);
        when(userRepository.countByRole(Role.ADMIN)).thenReturn(1L);
        when(userRepository.countByRole(Role.TEACHER)).thenReturn(1L);
        when(userRepository.countByRole(Role.STUDENT)).thenReturn(3L);
        when(userRepository.countByActiveTrue()).thenReturn(5L);
        when(userRepository.countByActiveFalse()).thenReturn(0L);
        when(courseRepository.count()).thenReturn(2L);
        when(assignmentRepository.count()).thenReturn(4L);
        when(submissionRepository.count()).thenReturn(1L);
        when(taskRepository.count()).thenReturn(6L);
        when(submissionRepository.findAll()).thenReturn(Collections.emptyList());
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        when(announcementRepository.findAllOrdered()).thenReturn(Collections.emptyList());

        Map<String, Object> res = dashboardService.getAdminDashboard();
        assertEquals(5L, res.get("totalUsers"));
        assertEquals(2L, res.get("totalCourses"));
    }
}
