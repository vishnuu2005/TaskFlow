package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaskEntityTest {

    @Test
    void setCompleted_UpdatesStatusAutomatically() {
        Task task = new Task();
        assertFalse(task.isCompleted());
        assertEquals("PENDING", task.getStatus());

        task.setCompleted(true);
        assertTrue(task.isCompleted());
        assertEquals("COMPLETED", task.getStatus());

        task.setCompleted(false);
        assertFalse(task.isCompleted());
        assertEquals("PENDING", task.getStatus());
    }
}
