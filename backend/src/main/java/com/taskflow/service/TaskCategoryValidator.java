package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class TaskCategoryValidator {

    private TaskCategoryValidator() {
    }

public static String normalize(String category) {
    if (category == null || category.isBlank()) {
        return "General";
    }

    String value = category.strip()
        .replaceAll("\\s+", " ");

    if (value.length() > 50) {
        throw new IllegalArgumentException(
            "Category exceeds maximum length");
    }

    return value;
}

public static boolean sameCategory(
        String first, String second) {

    return normalize(first)
        .equalsIgnoreCase(normalize(second));
}

public static List<String> uniqueCategories(
        List<String> categories) {

    Map<String, String> unique = new LinkedHashMap<>();

    for (String category : categories) {
        String value = normalize(category);

        unique.putIfAbsent(
            value.toLowerCase(Locale.ROOT), value);
    }

    return List.copyOf(unique.values());
}

}