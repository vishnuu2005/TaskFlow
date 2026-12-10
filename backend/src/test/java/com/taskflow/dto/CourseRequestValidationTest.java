package com.taskflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CourseRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validCourseRequest_HasNoViolations() {
        CourseRequest req = new CourseRequest("Databases", "CS302", "SQL & NoSQL", 1L);
        assertTrue(validator.validate(req).isEmpty());
    }

    @Test
    void blankCode_FailsValidation() {
        CourseRequest req = new CourseRequest("Databases", "", "Desc", 1L);
        assertFalse(validator.validate(req).isEmpty());
    }
}
