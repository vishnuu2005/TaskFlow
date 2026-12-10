package com.taskflow.util;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class DateTimeUtilsTest {

    @Test
    void parseOrDefault_HandlesBlankAndValidDates() {
        LocalDate fallback = LocalDate.of(2026, 12, 1);
        assertEquals(fallback, DateTimeUtils.parseOrDefault(" ", fallback));
        assertEquals(LocalDate.of(2026, 12, 15), DateTimeUtils.parseOrDefault("2026-12-15", fallback));
    }

    @Test
    void isOverdue_ChecksBeforeReferenceDate() {
        LocalDate today = LocalDate.of(2026, 12, 10);
        assertTrue(DateTimeUtils.isOverdue(today.minusDays(1), today));
        assertFalse(DateTimeUtils.isOverdue(today, today));
        assertFalse(DateTimeUtils.isOverdue(null, today));
    }
}
