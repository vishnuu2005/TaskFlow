package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TaskSearchNormalizerTest {

@Test
void normalizesSearchText() {
    assertEquals("java practice",
        TaskSearchNormalizer.normalize(" JAVA   Practice "));
}

@Test
void removesDuplicateKeywords() {
    assertEquals(List.of("java", "code"),
        TaskSearchNormalizer.keywords("java code java"));
}

@Test
void searchesMultipleFields() {
    assertTrue(TaskSearchNormalizer.matches(
        "java study", "Java Programming", "Study notes"));
}

@Test
void rejectsNonMatchingQuery() {
    assertFalse(TaskSearchNormalizer.matches(
        "Python", "Java Programming"));
}

@Test
void handlesEmptySearch() {
    assertTrue(TaskSearchNormalizer.matches("", "Task"));
}


@Test
void validatesMultipleKeywordMatching() {
    assertTrue(TaskSearchNormalizer.matches(
        "JAVA python", "Java course", "Python practice"));

    assertFalse(TaskSearchNormalizer.matches(
        "java python", "Java course"));

    assertEquals(List.of("java", "python"),
        TaskSearchNormalizer.keywords(" Java JAVA Python "));

    assertTrue(TaskSearchNormalizer.matches(null, "Task"));
}
}