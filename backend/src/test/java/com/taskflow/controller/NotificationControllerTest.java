package com.taskflow.controller;

import com.taskflow.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    @Mock private NotificationService notificationService;
    private NotificationController controller;

    @BeforeEach
    void setUp() {
        controller = new NotificationController(notificationService);
    }

    @Test
    void getUnreadCount_ReturnsCountMap() {
        when(notificationService.getUnreadCount()).thenReturn(3L);
        ResponseEntity<Map<String, Long>> res = controller.getUnreadCount();
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(3L, res.getBody().get("unreadCount"));
    }

    @Test
    void markAllAsRead_CallsService() {
        ResponseEntity<Map<String, String>> res = controller.markAllAsRead();
        verify(notificationService).markAllAsRead();
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void getMyNotifications_ReturnsOk() {
        when(notificationService.getMyNotifications()).thenReturn(Collections.emptyList());
        assertEquals(HttpStatus.OK, controller.getMyNotifications().getStatusCode());
    }
}
