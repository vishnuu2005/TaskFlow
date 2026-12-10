package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AssignmentSubmissionEntityTest {

    @Test
    void constructor_SetsSubmittedStatusAndTimestamp() {
        Assignment a = new Assignment();
        User s = new User();
        AssignmentSubmission sub = new AssignmentSubmission(a, s, "Done", "https://example.com");

        assertEquals("SUBMITTED", sub.getStatus());
        assertNotNull(sub.getSubmittedAt());
        assertNull(sub.getGrade());
    }
}
