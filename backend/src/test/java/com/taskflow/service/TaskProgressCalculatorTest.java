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

}