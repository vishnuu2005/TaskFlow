package com.taskflow.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StringSanitizerTest {

    @Test
    void trimToNull_ConvertsBlankToNull() {
        assertNull(StringSanitizer.trimToNull("   "));
        assertEquals("abc", StringSanitizer.trimToNull("  abc  "));
    }

    @Test
    void truncate_RespectsMaxLength() {
        assertEquals("Task", StringSanitizer.truncate("TaskFlow", 4));
        assertEquals("Hi", StringSanitizer.truncate("Hi", 10));
    }
}
