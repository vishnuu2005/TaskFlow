package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class TaskPagination {

    private TaskPagination() {
    }

public static <T> List<T> paginate(
        List<T> items, int page, int size) {

    Objects.requireNonNull(items);

    if (page < 0 || size < 1 || size > 100) {
        throw new IllegalArgumentException(
            "Invalid pagination parameters");
    }

    long offset = (long) page * size;

    if (offset >= items.size()) {
        return List.of();
    }

    int start = (int) offset;

    int end = (int) Math.min(
        (long) start + size, items.size());

    return List.copyOf(items.subList(start, end));
}

public static int totalPages(int total, int size) {
    if (total < 0 || size < 1 || size > 100) {
        throw new IllegalArgumentException("Invalid page size");
    }

    return (int) ((total + (long) size - 1) / size);
}

}