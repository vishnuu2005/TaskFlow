package com.taskflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validTaskRequest_HasNoViolations() {
        TaskRequest req = new TaskRequest("Study", "Review notes", "HIGH", LocalDate.now().plusDays(1));
        assertTrue(validator.validate(req).isEmpty());
    }

    @Test
    void blankTitleOrInvalidPriority_FailsValidation() {
        TaskRequest req = new TaskRequest("  ", "Desc", "INVALID", LocalDate.now());
        assertFalse(validator.validate(req).isEmpty());
    }
}
