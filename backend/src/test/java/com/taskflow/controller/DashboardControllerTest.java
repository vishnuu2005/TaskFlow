package com.taskflow.controller;

import com.taskflow.service.DashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock private DashboardService dashboardService;
    private DashboardController controller;

    @BeforeEach
    void setUp() {
        controller = new DashboardController(dashboardService);
    }

    @Test
    void getAdminDashboard_DelegatesToService() {
        when(dashboardService.getAdminDashboard()).thenReturn(Map.of("totalUsers", 10L));
        ResponseEntity<Map<String, Object>> res = controller.getAdminDashboard();
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(10L, res.getBody().get("totalUsers"));
    }

    @Test
    void getTeacherDashboard_DelegatesToService() {
        when(dashboardService.getTeacherDashboard()).thenReturn(Map.of("courses", 2));
        assertEquals(HttpStatus.OK, controller.getTeacherDashboard().getStatusCode());
    }

    @Test
    void getStudentDashboard_DelegatesToService() {
        when(dashboardService.getStudentDashboard()).thenReturn(Map.of("pendingTasks", 4));
        assertEquals(HttpStatus.OK, controller.getStudentDashboard().getStatusCode());
    }
}
