package com.taskflow.controller;

import com.taskflow.dto.CategoryDto;
import com.taskflow.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock private CategoryService categoryService;
    private CategoryController controller;

    @BeforeEach
    void setUp() {
        controller = new CategoryController(categoryService);
    }

    @Test
    void getAllCategories_ReturnsList() {
        CategoryDto dto = new CategoryDto(1L, "Work", "Work tasks", "#3b82f6");
        when(categoryService.getAllCategories()).thenReturn(List.of(dto));

        ResponseEntity<List<CategoryDto>> res = controller.getAllCategories();
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(1, res.getBody().size());
    }

    @Test
    void deleteCategory_ReturnsSuccessMessage() {
        ResponseEntity<Map<String, String>> res = controller.deleteCategory(1L);
        verify(categoryService).deleteCategory(1L);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }
}
