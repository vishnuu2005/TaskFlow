package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserEntityTest {

    @Test
    void defaultsAndNullSafeRole_BehaveCorrectly() {
        User user = new User();
        assertEquals(Role.STUDENT, user.getRole());
        assertTrue(user.isActive());

        user.setRole(null);
        assertEquals(Role.STUDENT, user.getRole());

        user.setRole(Role.TEACHER);
        assertEquals(Role.TEACHER, user.getRole());
    }
}
