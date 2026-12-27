package com.dung.book_management.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.dung.book_management.config.SecurityConfig;
import com.dung.book_management.dto.response.BookResponse;
import com.dung.book_management.exception.BookNotFoundException;
import com.dung.book_management.exception.DuplicateBookException;
import com.dung.book_management.service.BookService;

@WebMvcTest(BookController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class BookControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    BookService bookService;

    @Test
    void getById_shouldReturn200_whenBookExist() throws Exception {
        BookResponse book = new BookResponse(1L, "Mindset", 1L, "Carol S. Dweck", 2006, null, List.of());
        when(bookService.findById(1L)).thenReturn(book);

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Mindset"));
    }

    @Test
    void getById_shouldReturn404_whenBookDoesNotExist() throws Exception {
        when(bookService.findById(99L)).thenThrow(new BookNotFoundException(99L));
        mockMvc.perform(get("/api/v1/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void deleteById_shouldReturn204_whenBookExist() throws Exception {
        mockMvc.perform(delete("/api/v1/books/1")).andExpect(status().isNoContent());
        verify(bookService).delete(1L);
    }

    @Test
    void create_shouldReturn400_whenTitleIsBlank() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title": "", "authorId": 1, "publishedYear": 2006}
                        """))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).create(any());
    }

    @Test
    void create_shouldReturn409_whenDuplicateBook() throws Exception {
        when(bookService.create(any())).thenThrow(new DuplicateBookException("MindSet", "Carol S.Dweck"));
        mockMvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content("""
                {"title": "MindSet", "authorId": 1, "publishedYear": 2006}
                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @WithAnonymousUser
    void delete_shouldReturn401_whenNotLoggedIn() throws Exception {
        mockMvc.perform(delete("/api/v1/books/1")).andExpect(status().isUnauthorized());
        verify(bookService, never()).delete(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void delete_shouldReturn403_whenUserIsNotAdmin() throws Exception {
        mockMvc.perform(delete("/api/v1/books/1")).andExpect(status().isForbidden());
        verify(bookService, never()).delete(any());
    }

}
