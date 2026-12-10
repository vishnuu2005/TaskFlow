package com.taskflow.controller;

import com.taskflow.dto.AuthResponse;
import com.taskflow.dto.LoginRequest;
import com.taskflow.dto.RegisterRequest;
import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import com.taskflow.security.JwtService;
import com.taskflow.service.AuthService;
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
class AuthControllerTest {

    @Mock private AuthService authService;
    @Mock private JwtService jwtService;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        controller = new AuthController(authService, jwtService);
    }

    @Test
    void register_ReturnsCreatedWithUserId() {
        RegisterRequest req = new RegisterRequest("Alice", "alice@taskflow.com", "password123");
        when(authService.register(req)).thenReturn(42L);

        ResponseEntity<Map<String, Object>> res = controller.register(req);

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        assertEquals(42L, res.getBody().get("userId"));
    }

    @Test
    void login_ReturnsAuthResponseWithToken() {
        LoginRequest req = new LoginRequest("alice@taskflow.com", "password123");
        User user = new User();
        user.setName("Alice");
        user.setEmail("alice@taskflow.com");
        user.setRole(Role.STUDENT);

        when(authService.login(req)).thenReturn(user);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        ResponseEntity<AuthResponse> res = controller.login(req);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals("jwt-token", res.getBody().token());
        assertEquals("STUDENT", res.getBody().role());
    }
}
