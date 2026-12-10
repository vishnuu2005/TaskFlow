package com.taskflow.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CategoryEntityTest {

    @Test
    void constructor_DefaultsColorWhenNull() {
        Category cat = new Category("Research", "Papers", null);
        assertEquals("Research", cat.getName());
        assertEquals("#8b5cf6", cat.getColor());
    }
}
