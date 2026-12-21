package com.dung.book_management.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dung.book_management.dto.request.AuthorRequest;
import com.dung.book_management.exception.AuthorNotFoundException;
import com.dung.book_management.exception.DuplicateAuthorException;
import com.dung.book_management.repository.AuthorRepository;
import com.dung.book_management.repository.BookRepository;
import com.dung.book_management.repository.CategoryRepository;

@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {
    @Mock
    BookRepository bookRepository;
    @Mock
    AuthorRepository authorRepository;
    @Mock
    CategoryRepository categoryRepository;

    @InjectMocks
    AuthorService authorService;

    @Test
    void findById_shouldThrowNotFound_whenAuthorDoesNotExist() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(AuthorNotFoundException.class, () -> authorService.findById(99L));
    }

    @Test
    void create_shouldThrowDuplicate_whenAuthorExists() {
        AuthorRequest request = new AuthorRequest("Carol S.Dweck", "American", 1946);
        when(authorRepository.existsByNameIgnoreCaseAndNationalityIgnoreCase("Carol S.Dweck", "American"))
                .thenReturn(true);
        assertThrows(DuplicateAuthorException.class, () -> authorService.create(request));
        verify(authorRepository, never()).save(any());
    }
}
