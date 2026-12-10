package com.taskflow.util;

import java.util.Collections;
import java.util.List;

public final class PaginationUtils {

    private PaginationUtils() {
    }

    public static <T> List<T> slice(List<T> items, int page, int size) {
        if (items == null || items.isEmpty() || size <= 0) {
            return Collections.emptyList();
        }
        int safePage = Math.max(0, page);
        int fromIndex = safePage * size;
        if (fromIndex >= items.size()) {
            return Collections.emptyList();
        }
        int toIndex = Math.min(fromIndex + size, items.size());
        return items.subList(fromIndex, toIndex);
    }
}
