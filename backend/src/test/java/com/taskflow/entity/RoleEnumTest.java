package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RoleEnumTest {

    @Test
    void values_ContainsAdminTeacherAndStudent() {
        assertEquals(3, Role.values().length);
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
        assertEquals(Role.TEACHER, Role.valueOf("TEACHER"));
        assertEquals(Role.STUDENT, Role.valueOf("STUDENT"));
    }
}
