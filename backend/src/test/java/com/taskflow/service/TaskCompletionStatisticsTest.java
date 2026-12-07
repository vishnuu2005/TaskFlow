package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TaskCompletionStatisticsTest {

@Test
void calculatesCompletionRate() {
    assertEquals(75.0,
        TaskCompletionStatistics.completionRate(20, 15),
        0.001);
}

@Test
void handlesEmptyTaskList() {
    assertEquals(0.0,
        TaskCompletionStatistics.completionRate(0, 0),
        0.001);
}

@Test
void calculatesPendingTasks() {
    assertEquals(5,
        TaskCompletionStatistics.pendingTasks(20, 15));
}

@Test
void rejectsInvalidCounts() {
    assertThrows(IllegalArgumentException.class,
        () -> TaskCompletionStatistics.completionRate(5, 8));
}


@Test
void summarizesFullyCompletedWorkload() {
    Map<String, Number> result =
        TaskCompletionStatistics.summarize(10, 10);

    assertEquals(0, result.get("pending").intValue());
    assertEquals(100.0,
        result.get("completionRate").doubleValue(), 0.001);
}
}