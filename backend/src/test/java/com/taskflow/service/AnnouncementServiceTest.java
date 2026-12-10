package com.taskflow.service;

import com.taskflow.dto.AnnouncementRequest;
import com.taskflow.dto.AnnouncementResponse;
import com.taskflow.entity.Announcement;
import com.taskflow.entity.Course;
import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import com.taskflow.repository.AnnouncementRepository;
import com.taskflow.repository.CourseRepository;
import com.taskflow.repository.EnrollmentRepository;
import com.taskflow.repository.UserRepository;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnnouncementServiceTest {

    @Mock private AnnouncementRepository announcementRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private UserRepository userRepository;
    @Mock private NotificationService notificationService;

    private AnnouncementService announcementService;
    private User admin;
    private User teacher;
    private User student;

    @BeforeEach
    void setUp() {
        announcementService = new AnnouncementService(
                announcementRepository, courseRepository, enrollmentRepository, userRepository, notificationService
        );
        admin = new User();
        admin.setId(1L);
        admin.setName("Admin");
        admin.setEmail("admin@taskflow.com");
        admin.setRole(Role.ADMIN);

        teacher = new User();
        teacher.setId(2L);
        teacher.setName("Teacher");
        teacher.setEmail("teacher@taskflow.com");
        teacher.setRole(Role.TEACHER);

        student = new User();
        student.setId(3L);
        student.setName("Student");
        student.setEmail("student@taskflow.com");
        student.setRole(Role.STUDENT);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(String email) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, "pass", Collections.emptyList())
        );
    }

    @Test
    void createAnnouncement_PlatformWideByAdmin_Succeeds() {
        authenticate("admin@taskflow.com");
        when(userRepository.findByEmail("admin@taskflow.com")).thenReturn(Optional.of(admin));
        when(userRepository.findAll()).thenReturn(List.of(admin, student));
        when(announcementRepository.save(any(Announcement.class))).thenAnswer(inv -> {
            Announcement a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });

        AnnouncementResponse res = announcementService.createAnnouncement(
                new AnnouncementRequest("Maintenance", "Scheduled tonight", null, "HIGH")
        );

        assertEquals("Maintenance", res.title());
        assertEquals("HIGH", res.priority());
        verify(announcementRepository).save(any(Announcement.class));
    }

    @Test
    void createAnnouncement_PlatformWideByTeacher_ThrowsForbidden() {
        authenticate("teacher@taskflow.com");
        when(userRepository.findByEmail("teacher@taskflow.com")).thenReturn(Optional.of(teacher));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                announcementService.createAnnouncement(new AnnouncementRequest("Hello", "Body", null, "NORMAL"))
        );
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void createAnnouncement_CourseByOwningTeacher_Succeeds() {
        authenticate("teacher@taskflow.com");
        Course course = new Course("CS101", "CS101", "Intro", teacher);
        course.setId(5L);
        when(userRepository.findByEmail("teacher@taskflow.com")).thenReturn(Optional.of(teacher));
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByCourse_Id(5L)).thenReturn(Collections.emptyList());
        when(announcementRepository.save(any(Announcement.class))).thenAnswer(inv -> {
            Announcement a = inv.getArgument(0);
            a.setId(11L);
            return a;
        });

        AnnouncementResponse res = announcementService.createAnnouncement(
                new AnnouncementRequest("Quiz", "Tomorrow", 5L, "URGENT")
        );

        assertEquals("Quiz", res.title());
        assertEquals(5L, res.courseId());
    }
}
