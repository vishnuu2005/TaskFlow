package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TaskDeadlineCalculatorTest {

@Test
void calculatesRemainingDays() {
    LocalDate today = LocalDate.of(2026, 12, 1);

    assertEquals(5,
        TaskDeadlineCalculator.daysRemaining(
            today, today.plusDays(5)));
}

@Test
void detectsOverdueTasks() {
    LocalDate today = LocalDate.now();

    assertTrue(TaskDeadlineCalculator.isOverdue(
        today, today.minusDays(1), false));
}

@Test
void ignoresCompletedTasks() {
    LocalDate today = LocalDate.now();

    assertFalse(TaskDeadlineCalculator.isOverdue(
        today, today.minusDays(1), true));
}

@Test
void detectsUpcomingDeadlines() {
    LocalDate today = LocalDate.now();

    assertTrue(TaskDeadlineCalculator.isDueSoon(
        today, today.plusDays(2), 3));
}


@Test
void recognizesDeadlineToday() {
    LocalDate today = LocalDate.of(2026, 12, 7);

    assertEquals(0,
        TaskDeadlineCalculator.daysRemaining(today, today));

    assertFalse(
        TaskDeadlineCalculator.isOverdue(today, today, false));
}
}