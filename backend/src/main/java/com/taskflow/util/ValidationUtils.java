package com.taskflow.util;

import java.util.Set;

public final class ValidationUtils {

    private static final Set<String> VALID_PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH");

    private ValidationUtils() {
    }

    public static String normalizePriority(String priority) {
        if (priority == null || priority.isBlank()) {
            return "MEDIUM";
        }
        String upper = priority.trim().toUpperCase();
        return VALID_PRIORITIES.contains(upper) ? upper : "MEDIUM";
    }

    public static boolean isValidHexColor(String color) {
        return color != null && color.trim().matches("^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$");
    }
}
