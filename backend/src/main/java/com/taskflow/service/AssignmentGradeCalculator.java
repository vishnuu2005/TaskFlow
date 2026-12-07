package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class AssignmentGradeCalculator {

    private AssignmentGradeCalculator() {
    }

public static double percentage(
        double marks, double maximum) {

    if (!Double.isFinite(marks)
        || !Double.isFinite(maximum)
        || maximum <= 0
        || marks < 0
        || marks > maximum) {

        throw new IllegalArgumentException("Invalid marks");
    }

    return marks / maximum * 100;
}

public static String grade(
        double marks, double maximum) {

    double result = percentage(marks, maximum);

    if (result >= 90) return "A+";
    if (result >= 80) return "A";
    if (result >= 70) return "B";
    if (result >= 60) return "C";
    if (result >= 40) return "D";

    return "F";
}

public static boolean hasPassed(
        double marks, double maximum) {

    return percentage(marks, maximum) >= 40;
}

}