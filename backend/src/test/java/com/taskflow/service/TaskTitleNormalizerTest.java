package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TaskTitleNormalizerTest {

@Test
void normalizesWhitespace() {
    assertEquals("Study Java",
        TaskTitleNormalizer.normalize("  Study   Java  "));
}

@Test
void rejectsEmptyTitle() {
    assertThrows(IllegalArgumentException.class,
        () -> TaskTitleNormalizer.normalize(" "));
}

@Test
void rejectsLongTitle() {
    assertThrows(IllegalArgumentException.class,
        () -> TaskTitleNormalizer.normalize("a".repeat(151)));
}

@Test
void rejectsNullTitle() {
    assertThrows(IllegalArgumentException.class,
        () -> TaskTitleNormalizer.normalize(null));
}


@Test
void acceptsMaximumLengthTitle() {
    assertEquals("a".repeat(150),
        TaskTitleNormalizer.normalize("a".repeat(150)));
}
}