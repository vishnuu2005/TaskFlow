package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TaskPaginationTest {

@Test
void returnsRequestedPage() {
    assertEquals(List.of(3, 4),
        TaskPagination.paginate(
            List.of(1, 2, 3, 4, 5), 1, 2));
}

@Test
void handlesLastPage() {
    assertEquals(List.of(5),
        TaskPagination.paginate(
            List.of(1, 2, 3, 4, 5), 2, 2));
}

@Test
void handlesOutOfRangePage() {
    assertTrue(TaskPagination.paginate(
        List.of(1, 2), 5, 2).isEmpty());
}

@Test
void calculatesTotalPages() {
    assertEquals(3, TaskPagination.totalPages(25, 10));
}

@Test
void rejectsInvalidPageSize() {
    assertThrows(IllegalArgumentException.class,
        () -> TaskPagination.paginate(List.of(1), 0, 0));
}

}