package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class TaskDeadlineCalculator {

    private TaskDeadlineCalculator() {
    }

public static long daysRemaining(
        LocalDate today, LocalDate deadline) {

    Objects.requireNonNull(today);
    Objects.requireNonNull(deadline);

    return ChronoUnit.DAYS.between(today, deadline);
}

public static boolean isOverdue(
        LocalDate today,
        LocalDate deadline,
        boolean completed) {

    return !completed
        && deadline != null
        && deadline.isBefore(today);
}

public static boolean isDueSoon(
        LocalDate today,
        LocalDate deadline,
        int days) {

    if (days < 0) {
        throw new IllegalArgumentException("Invalid range");
    }

    if (deadline == null) {
        return false;
    }

    long remaining = daysRemaining(today, deadline);

    return remaining >= 0 && remaining <= days;
}

}