package com.taskflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validRegisterRequest_HasNoViolations() {
        RegisterRequest req = new RegisterRequest("Bob", "bob@taskflow.com", "SecurePass123");
        assertTrue(validator.validate(req).isEmpty());
    }

    @Test
    void shortPasswordOrBadEmail_FailsValidation() {
        RegisterRequest req = new RegisterRequest("Bob", "not-an-email", "123");
        assertEquals(2, validator.validate(req).size());
    }
}
