package com.dung.book_management.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.dung.book_management.config.SecurityConfig;
import com.dung.book_management.dto.response.CategoryResponse;
import com.dung.book_management.exception.CategoryNotFoundException;
import com.dung.book_management.service.CategoryService;

@WebMvcTest(CategoryController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class CategoryControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    CategoryService categoryService;

    @Test
    void getById_shouldReturn200_whenCategoryExists() throws Exception {
        CategoryResponse category = new CategoryResponse(1L, "Fantasy");
        when(categoryService.findById(1L)).thenReturn(category);
        mockMvc.perform(get("/api/v1/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Fantasy"));
    }

    @Test
    void getById_shouldReturn404_whenCategoryDoesNotExist() throws Exception {
        when(categoryService.findById(99L)).thenThrow(new CategoryNotFoundException(99L));
        mockMvc.perform(get("/api/v1/categories/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}
