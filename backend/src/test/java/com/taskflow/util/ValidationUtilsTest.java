package com.taskflow.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilsTest {

    @Test
    void normalizePriority_DefaultsToMediumOnInvalid() {
        assertEquals("HIGH", ValidationUtils.normalizePriority("high"));
        assertEquals("MEDIUM", ValidationUtils.normalizePriority("unknown"));
        assertEquals("MEDIUM", ValidationUtils.normalizePriority(null));
    }

    @Test
    void isValidHexColor_ValidatesCorrectly() {
        assertTrue(ValidationUtils.isValidHexColor("#8b5cf6"));
        assertFalse(ValidationUtils.isValidHexColor("blue"));
    }
}
