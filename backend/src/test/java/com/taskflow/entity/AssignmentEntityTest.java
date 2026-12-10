package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class AssignmentEntityTest {

    @Test
    void constructor_AppliesDefaultPriorityAndPointsWhenNull() {
        Course course = new Course();
        Assignment a = new Assignment("Lab", "Do lab", LocalDate.now(), null, null, null, course);

        assertEquals("MEDIUM", a.getPriority());
        assertEquals(100, a.getPoints());
        assertNotNull(a.getCreatedAt());
    }
}
