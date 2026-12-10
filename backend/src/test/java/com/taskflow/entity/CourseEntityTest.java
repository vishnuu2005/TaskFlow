package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CourseEntityTest {

    @Test
    void constructor_SetsFieldsAndActiveTrue() {
        User teacher = new User();
        teacher.setName("Prof");
        Course course = new Course("Systems", "CS301", "OS", teacher);

        assertEquals("Systems", course.getName());
        assertEquals("CS301", course.getCode());
        assertTrue(course.isActive());
        assertNotNull(course.getCreatedAt());
    }
}
