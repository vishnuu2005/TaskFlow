package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class TaskCalendarDates {

    private TaskCalendarDates() {
    }

public static LocalDate firstDayOfMonth(LocalDate date) {
    return date.withDayOfMonth(1);
}

public static LocalDate lastDayOfMonth(LocalDate date) {
    return date.withDayOfMonth(date.lengthOfMonth());
}

public static boolean isWeekend(LocalDate date) {
    DayOfWeek day = date.getDayOfWeek();

    return day == DayOfWeek.SATURDAY
        || day == DayOfWeek.SUNDAY;
}

public static List<LocalDate> workingDays(
        LocalDate start, LocalDate end) {

    if (end.isBefore(start)) {
        throw new IllegalArgumentException("Invalid date range");
    }

    if (ChronoUnit.DAYS.between(start, end) > 366) {
        throw new IllegalArgumentException("Date range too large");
    }

    return start.datesUntil(end.plusDays(1))
        .filter(date -> !isWeekend(date))
        .toList();
}

}