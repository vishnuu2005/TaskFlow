package com.taskflow.service;

import com.taskflow.dto.CategoryDto;
import com.taskflow.entity.Category;
import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import com.taskflow.repository.CategoryRepository;
import com.taskflow.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock private CategoryRepository categoryRepository;
    @Mock private UserRepository userRepository;

    private CategoryService categoryService;
    private User admin;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepository, userRepository);
        admin = new User();
        admin.setId(1L);
        admin.setEmail("admin@taskflow.com");
        admin.setRole(Role.ADMIN);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin@taskflow.com", "pass", Collections.emptyList())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getAllCategories_ReturnsMappedDtos() {
        Category cat = new Category("Work", "Work tasks", "#3b82f6");
        cat.setId(1L);
        when(categoryRepository.findAll()).thenReturn(List.of(cat));

        List<CategoryDto> result = categoryService.getAllCategories();

        assertEquals(1, result.size());
        assertEquals("Work", result.get(0).name());
    }

    @Test
    void createCategory_DuplicateName_ThrowsConflict() {
        when(userRepository.findByEmail("admin@taskflow.com")).thenReturn(Optional.of(admin));
        when(categoryRepository.existsByName("Work")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                categoryService.createCategory(new CategoryDto(null, "Work", "Desc", "#000"))
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void createCategory_ValidAdmin_SavesAndReturns() {
        when(userRepository.findByEmail("admin@taskflow.com")).thenReturn(Optional.of(admin));
        when(categoryRepository.existsByName("Study")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> {
            Category c = inv.getArgument(0);
            c.setId(2L);
            return c;
        });

        CategoryDto created = categoryService.createCategory(new CategoryDto(null, "Study", "Study tasks", "#10b981"));
        assertEquals(2L, created.id());
        assertEquals("Study", created.name());
    }
}
