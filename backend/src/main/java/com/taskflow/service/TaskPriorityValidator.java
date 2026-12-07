package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class TaskPriorityValidator {

    private TaskPriorityValidator() {
    }

private static final Set<String> ALLOWED =
    Set.of("LOW", "MEDIUM", "HIGH");

public static String normalize(String priority) {
    if (priority == null || priority.isBlank()) {
        return "MEDIUM";
    }

    String value = priority.strip()
        .toUpperCase(Locale.ROOT);

    if (!ALLOWED.contains(value)) {
        throw new IllegalArgumentException("Invalid priority");
    }

    return value;
}

public static int rank(String priority) {
    return switch (normalize(priority)) {
        case "HIGH" -> 3;
        case "MEDIUM" -> 2;
        default -> 1;
    };
}

public static boolean isHighPriority(String priority) {
    return "HIGH".equals(normalize(priority));
}

}