package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class AssignmentGradeCalculatorTest {

@Test
void calculatesPercentage() {
    assertEquals(80.0,
        AssignmentGradeCalculator.percentage(40, 50),
        0.001);
}

@Test
void calculatesGrade() {
    assertEquals("A+",
        AssignmentGradeCalculator.grade(95, 100));
}

@Test
void detectsFailedAssignment() {
    assertFalse(
        AssignmentGradeCalculator.hasPassed(20, 100));
}

@Test
void rejectsExcessiveMarks() {
    assertThrows(IllegalArgumentException.class,
        () -> AssignmentGradeCalculator.grade(110, 100));
}

@Test
void rejectsInvalidMaximum() {
    assertThrows(IllegalArgumentException.class,
        () -> AssignmentGradeCalculator.percentage(0, 0));
}

}