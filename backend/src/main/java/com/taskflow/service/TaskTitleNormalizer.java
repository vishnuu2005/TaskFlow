package com.taskflow.service;

import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;


public final class TaskTitleNormalizer {

    private TaskTitleNormalizer() {
    }

public static String normalize(String title) {
    if (title == null) {
        throw new IllegalArgumentException("Title is required");
    }

    String result = title.strip().replaceAll("\\s+", " ");

    if (result.isBlank() || result.length() > 150) {
        throw new IllegalArgumentException("Invalid title length");
    }

    return result;
}

}