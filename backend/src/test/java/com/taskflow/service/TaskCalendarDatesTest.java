package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TaskCalendarDatesTest {

@Test
void findsFirstDayOfMonth() {
    assertEquals(LocalDate.of(2026, 12, 1),
        TaskCalendarDates.firstDayOfMonth(
            LocalDate.of(2026, 12, 15)));
}

@Test
void handlesLeapYear() {
    assertEquals(LocalDate.of(2028, 2, 29),
        TaskCalendarDates.lastDayOfMonth(
            LocalDate.of(2028, 2, 1)));
}

@Test
void identifiesWeekend() {
    assertTrue(TaskCalendarDates.isWeekend(
        LocalDate.of(2026, 12, 5)));
}

@Test
void calculatesWorkingDays() {
    assertEquals(5, TaskCalendarDates.workingDays(
        LocalDate.of(2026, 12, 7),
        LocalDate.of(2026, 12, 13)).size());
}

@Test
void rejectsReversedDates() {
    LocalDate today = LocalDate.now();

    assertThrows(IllegalArgumentException.class,
        () -> TaskCalendarDates.workingDays(
            today, today.minusDays(1)));
}

}