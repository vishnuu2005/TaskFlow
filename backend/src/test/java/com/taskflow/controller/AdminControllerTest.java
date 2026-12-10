package com.taskflow.controller;

import com.taskflow.dto.UserSummaryResponse;
import com.taskflow.service.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock private AdminService adminService;
    private AdminController controller;

    @BeforeEach
    void setUp() {
        controller = new AdminController(adminService);
    }

    @Test
    void listUsers_ReturnsOk() {
        when(adminService.listUsers(null, null)).thenReturn(Collections.emptyList());
        ResponseEntity<List<UserSummaryResponse>> res = controller.listUsers(null, null);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void updateUserStatus_ReturnsUpdatedUser() {
        UserSummaryResponse updated = new UserSummaryResponse(1L, "Bob", "bob@taskflow.com", "STUDENT", false, "2026-12-10");
        when(adminService.updateUserStatus(1L, false)).thenReturn(updated);

        ResponseEntity<UserSummaryResponse> res = controller.updateUserStatus(1L, java.util.Map.of("active", false));
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertFalse(res.getBody().active());
    }
}
