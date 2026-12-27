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
import com.dung.book_management.dto.response.AuthorResponse;
import com.dung.book_management.exception.AuthorNotFoundException;
import com.dung.book_management.service.AuthorService;

@WebMvcTest(AuthorController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class AuthorControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    AuthorService authorService;

    @Test
    void getById_shouldReturn200_whenAuthorExist() throws Exception {
        AuthorResponse author = new AuthorResponse(1L, "Carol S.Dweck", "American", 1946);
        when(authorService.findById(1L)).thenReturn(author);
        mockMvc.perform(get("/api/v1/authors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Carol S.Dweck"));
    }

    @Test
    void getById_shouldReturn404_whenAuthorDoesNotExist() throws Exception {
        when(authorService.findById(99L)).thenThrow(new AuthorNotFoundException(99L));
        mockMvc.perform(get("/api/v1/authors/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}
