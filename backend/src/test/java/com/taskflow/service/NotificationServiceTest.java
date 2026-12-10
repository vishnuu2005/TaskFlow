package com.taskflow.service;

import com.taskflow.dto.NotificationResponse;
import com.taskflow.entity.Notification;
import com.taskflow.entity.User;
import com.taskflow.repository.NotificationRepository;
import com.taskflow.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository userRepository;

    private NotificationService notificationService;
    private User user;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(notificationRepository, userRepository);
        user = new User();
        user.setId(1L);
        user.setEmail("user@taskflow.com");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user@taskflow.com", "pass", Collections.emptyList())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createNotification_NullRecipient_DoesNotSave() {
        notificationService.createNotification(null, "Title", "Msg", "SYSTEM", "/");
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void getMyNotifications_ReturnsUserNotifications() {
        Notification n = new Notification(user, "Due", "Task due", "DUE_DATE", "/tasks");
        n.setId(5L);
        when(userRepository.findByEmail("user@taskflow.com")).thenReturn(Optional.of(user));
        when(notificationRepository.findByUser_IdOrderByCreatedAtDesc(1L)).thenReturn(List.of(n));

        List<NotificationResponse> list = notificationService.getMyNotifications();
        assertEquals(1, list.size());
        assertEquals("Due", list.get(0).title());
    }

    @Test
    void markAsRead_OtherUserNotification_ThrowsForbidden() {
        User other = new User();
        other.setId(99L);
        Notification n = new Notification(other, "Secret", "Msg", "SYSTEM", "/");
        n.setId(7L);

        when(userRepository.findByEmail("user@taskflow.com")).thenReturn(Optional.of(user));
        when(notificationRepository.findById(7L)).thenReturn(Optional.of(n));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                notificationService.markAsRead(7L)
        );
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }
}
