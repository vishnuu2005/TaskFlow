package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TaskProgressCalculatorTest {

@Test
void calculatesSubtaskProgress() {
    assertEquals(75,
        TaskProgressCalculator.progressPercentage(4, 3));
}

@Test
void handlesNoSubtasks() {
    assertEquals(0,
        TaskProgressCalculator.progressPercentage(0, 0));
}

@Test
void detectsCompletedProgress() {
    assertEquals("COMPLETED",
        TaskProgressCalculator.progressStatus(5, 5));
}

@Test
void detectsInProgressStatus() {
    assertEquals("IN_PROGRESS",
        TaskProgressCalculator.progressStatus(5, 2));
}

@Test
void rejectsInvalidSubtaskCounts() {
    assertThrows(IllegalArgumentException.class,
        () -> TaskProgressCalculator.progressPercentage(3, 5));
}


@Test
void validatesProgressBoundaries() {
    assertEquals(0,
        TaskProgressCalculator.progressPercentage(10, 0));

    assertEquals(100,
        TaskProgressCalculator.progressPercentage(10, 10));

    assertEquals("PENDING",
        TaskProgressCalculator.progressStatus(10, 0));

    assertThrows(IllegalArgumentException.class,
        () -> TaskProgressCalculator.progressPercentage(-1, 0));

    assertThrows(IllegalArgumentException.class,
        () -> TaskProgressCalculator.progressPercentage(10, -1));
}
}