package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AnnouncementEntityTest {

    @Test
    void constructor_DefaultsPriorityToNormal() {
        User author = new User();
        Announcement a = new Announcement("Update", "Details", null, author, null);
        assertEquals("NORMAL", a.getPriority());
        assertNotNull(a.getCreatedAt());
    }
}
