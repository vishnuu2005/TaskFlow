package com.taskflow.util;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PaginationUtilsTest {

    @Test
    void slice_ReturnsExpectedSublistAndHandlesOutOfBounds() {
        List<Integer> data = List.of(1, 2, 3, 4, 5);
        assertEquals(List.of(1, 2), PaginationUtils.slice(data, 0, 2));
        assertEquals(List.of(5), PaginationUtils.slice(data, 2, 2));
        assertTrue(PaginationUtils.slice(data, 10, 2).isEmpty());
    }
}
