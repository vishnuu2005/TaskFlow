package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class TaskProgressCalculator {

    private TaskProgressCalculator() {
    }

public static int progressPercentage(
        int totalSubtasks, int completedSubtasks) {

    validate(totalSubtasks, completedSubtasks);

    if (totalSubtasks == 0) {
        return 0;
    }

    return (int) Math.round(
        completedSubtasks * 100.0 / totalSubtasks);
}

public static String progressStatus(
        int totalSubtasks, int completedSubtasks) {

    validate(totalSubtasks, completedSubtasks);

    if (completedSubtasks == 0) {
        return "PENDING";
    }

    if (completedSubtasks == totalSubtasks) {
        return "COMPLETED";
    }

    return "IN_PROGRESS";
}

public static Map<String, Object> summarize(
        int totalSubtasks, int completedSubtasks) {

    validate(totalSubtasks, completedSubtasks);

    return Map.of(
        "total", totalSubtasks,
        "completed", completedSubtasks,
        "remaining", totalSubtasks - completedSubtasks,
        "percentage", progressPercentage(
            totalSubtasks, completedSubtasks),
        "status", progressStatus(
            totalSubtasks, completedSubtasks));
}

private static void validate(int total, int completed) {
    if (total < 0 || completed < 0 || completed > total) {
        throw new IllegalArgumentException(
            "Invalid subtask counts");
    }
}

}