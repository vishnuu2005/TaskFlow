package com.taskflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProfileUpdateRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validProfileUpdateRequest_HasNoViolations() {
        ProfileUpdateRequest req = new ProfileUpdateRequest("Alice", "oldPass123", "newPass1234");
        assertTrue(validator.validate(req).isEmpty());
    }

    @Test
    void shortNewPassword_FailsValidation() {
        ProfileUpdateRequest req = new ProfileUpdateRequest("Alice", "oldPass123", "short");
        assertFalse(validator.validate(req).isEmpty());
    }
}
