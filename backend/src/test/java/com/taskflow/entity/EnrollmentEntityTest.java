package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnrollmentEntityTest {

    @Test
    void constructor_SetsCourseStudentAndTimestamp() {
        Course course = new Course();
        User student = new User();
        Enrollment e = new Enrollment(course, student);

        assertSame(course, e.getCourse());
        assertSame(student, e.getStudent());
        assertNotNull(e.getEnrolledAt());
    }
}
