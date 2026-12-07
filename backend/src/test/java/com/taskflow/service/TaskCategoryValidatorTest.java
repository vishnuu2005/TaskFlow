package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TaskCategoryValidatorTest {

@Test
void providesDefaultCategory() {
    assertEquals("General",
        TaskCategoryValidator.normalize(null));
}

@Test
void normalizesWhitespace() {
    assertEquals("Software Development",
        TaskCategoryValidator.normalize(
            " Software   Development "));
}

@Test
void comparesCategoriesIgnoringCase() {
    assertTrue(TaskCategoryValidator.sameCategory(
        "Education", "education"));
}

@Test
void removesDuplicateCategories() {
    assertEquals(List.of("Work", "Study"),
        TaskCategoryValidator.uniqueCategories(
            List.of("Work", "work", "Study")));
}

@Test
void rejectsLongCategory() {
    assertThrows(IllegalArgumentException.class,
        () -> TaskCategoryValidator.normalize("a".repeat(51)));
}

}