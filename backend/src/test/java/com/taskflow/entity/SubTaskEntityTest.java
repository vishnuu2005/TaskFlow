package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SubTaskEntityTest {

    @Test
    void constructorAndToggle_WorkAsExpected() {
        Task parent = new Task();
        SubTask sub = new SubTask("Step 1", false, parent);

        assertEquals("Step 1", sub.getTitle());
        assertFalse(sub.isCompleted());
        sub.setCompleted(true);
        assertTrue(sub.isCompleted());
    }
}
