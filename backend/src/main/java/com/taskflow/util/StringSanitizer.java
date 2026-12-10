package com.taskflow.util;

public final class StringSanitizer {

    private StringSanitizer() {
    }

    public static String trimToNull(String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String truncate(String input, int maxLength) {
        if (input == null || maxLength < 0) {
            return input;
        }
        return input.length() <= maxLength ? input : input.substring(0, maxLength);
    }
}
