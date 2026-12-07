package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TaskPriorityValidatorTest {

@Test
void normalizesPriority() {
    assertEquals("HIGH",
        TaskPriorityValidator.normalize(" high "));
}

@Test
void providesDefaultPriority() {
    assertEquals("MEDIUM",
        TaskPriorityValidator.normalize(null));
}

@Test
void rejectsUnknownPriority() {
    assertThrows(IllegalArgumentException.class,
        () -> TaskPriorityValidator.normalize("URGENT"));
}

@Test
void ranksPriorities() {
    assertTrue(TaskPriorityValidator.rank("HIGH")
        > TaskPriorityValidator.rank("LOW"));
}


@Test
void handlesBlankAndMixedCasePriority() {
    assertEquals("MEDIUM",
        TaskPriorityValidator.normalize(" "));

    assertEquals("LOW",
        TaskPriorityValidator.normalize("LoW"));
}
}