package com.taskflow.service;

import com.taskflow.entity.*;
import com.taskflow.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DueReminderSchedulerTest {

    @Mock private AssignmentRepository assignmentRepository;
    @Mock private AssignmentSubmissionRepository submissionRepository;
    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private TaskRepository taskRepository;
    @Mock private NotificationService notificationService;

    private DueReminderScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new DueReminderScheduler(
                assignmentRepository, submissionRepository, enrollmentRepository, taskRepository, notificationService
        );
    }

    @Test
    void checkApproachingDueDates_NotifiesForUnsubmittedAssignmentDueTomorrow() {
        User student = new User();
        student.setId(2L);
        User teacher = new User();
        teacher.setId(1L);
        Course course = new Course("Math", "M101", "Calc", teacher);
        course.setId(10L);
        Assignment assignment = new Assignment("HW1", "Solve", LocalDate.now().plusDays(1), "HIGH", 100, null, course);
        assignment.setId(5L);
        Enrollment enrollment = new Enrollment(course, student);

        when(assignmentRepository.findAll()).thenReturn(List.of(assignment));
        when(enrollmentRepository.findByCourse_Id(10L)).thenReturn(List.of(enrollment));
        when(submissionRepository.existsByAssignment_IdAndStudent_Id(5L, 2L)).thenReturn(false);
        when(taskRepository.findAll()).thenReturn(Collections.emptyList());

        scheduler.checkApproachingDueDates();

        verify(notificationService, times(1)).createNotification(
                eq(student), contains("HW1"), anyString(), eq("DUE_DATE"), eq("/assignments/5")
        );
    }
}
