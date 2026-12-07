package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class TaskSearchNormalizer {

    private TaskSearchNormalizer() {
    }

public static String normalize(String text) {
    if (text == null) {
        return "";
    }

    return text.strip()
        .toLowerCase(Locale.ROOT)
        .replaceAll("\\s+", " ");
}

public static List<String> keywords(String query) {
    String normalized = normalize(query);

    if (normalized.isEmpty()) {
        return List.of();
    }

    return Arrays.stream(normalized.split(" "))
        .distinct()
        .toList();
}

public static boolean matches(
        String query, String... fields) {

    String searchable = Arrays.stream(fields)
        .map(TaskSearchNormalizer::normalize)
        .collect(java.util.stream.Collectors.joining(" "));

    return keywords(query).stream()
        .allMatch(searchable::contains);
}

}