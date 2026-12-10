package com.taskflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validLoginRequest_HasNoViolations() {
        LoginRequest req = new LoginRequest("user@taskflow.com", "secret123");
        assertTrue(validator.validate(req).isEmpty());
    }

    @Test
    void blankPassword_FailsValidation() {
        LoginRequest req = new LoginRequest("user@taskflow.com", "");
        assertFalse(validator.validate(req).isEmpty());
    }
}
