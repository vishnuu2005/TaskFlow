package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class TaskCompletionStatistics {

    private TaskCompletionStatistics() {
    }

public static double completionRate(
        int total, int completed) {

    validate(total, completed);

    return total == 0
        ? 0.0
        : completed * 100.0 / total;
}

public static int pendingTasks(
        int total, int completed) {

    validate(total, completed);

    return total - completed;
}

public static Map<String, Number> summarize(
        int total, int completed) {

    validate(total, completed);

    Map<String, Number> result = new LinkedHashMap<>();

    result.put("total", total);
    result.put("completed", completed);
    result.put("pending", pendingTasks(total, completed));
    result.put("completionRate",
        completionRate(total, completed));

    return Collections.unmodifiableMap(result);
}

private static void validate(int total, int completed) {
    if (total < 0 || completed < 0 || completed > total) {
        throw new IllegalArgumentException("Invalid task counts");
    }
}

}