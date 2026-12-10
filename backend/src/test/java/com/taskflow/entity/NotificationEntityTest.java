package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NotificationEntityTest {

    @Test
    void constructor_DefaultsTypeToSystemAndUnread() {
        User user = new User();
        Notification n = new Notification(user, "Hello", "World", null, "/home");

        assertEquals("SYSTEM", n.getType());
        assertFalse(n.isRead());
        assertNotNull(n.getCreatedAt());
    }
}
