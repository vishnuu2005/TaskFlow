package com.taskflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validAssignmentRequest_HasNoViolations() {
        AssignmentRequest req = new AssignmentRequest("Project 1", "Build API", LocalDate.now(), "HIGH", 100, null);
        assertTrue(validator.validate(req).isEmpty());
    }

    @Test
    void zeroPoints_FailsValidation() {
        AssignmentRequest req = new AssignmentRequest("Project 1", "Build API", LocalDate.now(), "HIGH", 0, null);
        assertFalse(validator.validate(req).isEmpty());
    }
}
