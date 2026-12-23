package com.dung.book_management.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dung.book_management.dto.request.CategoryRequest;
import com.dung.book_management.exception.CategoryHasBooksException;
import com.dung.book_management.exception.DuplicateCategoryException;
import com.dung.book_management.repository.AuthorRepository;
import com.dung.book_management.repository.BookRepository;
import com.dung.book_management.repository.CategoryRepository;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    @Mock
    BookRepository bookRepository;
    @Mock
    AuthorRepository authorRepository;
    @Mock
    CategoryRepository categoryRepository;
    @InjectMocks
    CategoryService categoryService;

    @Test
    void create_shouldThrowDuplicate_whenCategoryExists() {
        CategoryRequest request = new CategoryRequest("Fantasy");
        when(categoryRepository.existsByNameIgnoreCase("Fantasy")).thenReturn(true);
        assertThrows(DuplicateCategoryException.class, () -> categoryService.create(request));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void delete_shouldThrowCategoryHasBook_whenCategoryHasBook() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(bookRepository.existsByCategoriesId(1L)).thenReturn(true);
        assertThrows(CategoryHasBooksException.class, () -> categoryService.delete(1L));
        verify(categoryRepository, never()).deleteById(any());
    }
}
