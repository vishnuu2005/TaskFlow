package com.taskflow.controller;

import com.taskflow.dto.ProfileUpdateRequest;
import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import com.taskflow.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    private UserController controller;
    private User user;

    @BeforeEach
    void setUp() {
        controller = new UserController(userRepository, passwordEncoder);
        user = new User();
        user.setId(1L);
        user.setName("Alice");
        user.setEmail("alice@taskflow.com");
        user.setRole(Role.STUDENT);
        user.setActive(true);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice@taskflow.com", "pw", Collections.emptyList())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUser_ReturnsProfileMap() {
        when(userRepository.findByEmail("alice@taskflow.com")).thenReturn(Optional.of(user));
        ResponseEntity<Map<String, Object>> res = controller.getCurrentUser();
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals("Alice", res.getBody().get("name"));
    }

    @Test
    void updateProfile_UpdatesName() {
        when(userRepository.findByEmail("alice@taskflow.com")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        ResponseEntity<Map<String, Object>> res = controller.updateProfile(
                new ProfileUpdateRequest("Alice Updated", null, null)
        );
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals("Alice Updated", user.getName());
    }
}
