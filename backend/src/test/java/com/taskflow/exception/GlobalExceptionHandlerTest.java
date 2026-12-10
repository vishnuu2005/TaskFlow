package com.taskflow.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleResponseStatus_ReturnsExpectedStatusAndMessage() {
        ResponseEntity<Map<String, Object>> res = handler.handleResponseStatus(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found")
        );
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
        assertEquals("Task not found", res.getBody().get("error"));
    }

    @Test
    void handleBadCredentials_Returns401() {
        ResponseEntity<Map<String, Object>> res = handler.handleBadCredentials(
                new BadCredentialsException("Invalid credentials")
        );
        assertEquals(HttpStatus.UNAUTHORIZED, res.getStatusCode());
        assertEquals(401, res.getBody().get("status"));
    }

    @Test
    void handleNotAuthenticated_Returns401() {
        ResponseEntity<Map<String, Object>> res = handler.handleNotAuthenticated(
                new AuthenticationCredentialsNotFoundException("Not logged in")
        );
        assertEquals(HttpStatus.UNAUTHORIZED, res.getStatusCode());
    }
}
