package com.dung.book_management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import com.dung.book_management.dto.request.BookRequest;
import com.dung.book_management.dto.response.BookResponse;
import com.dung.book_management.exception.BookNotFoundException;
import com.dung.book_management.exception.DuplicateBookException;
import com.dung.book_management.model.Author;
import com.dung.book_management.model.Book;
import com.dung.book_management.repository.AuthorRepository;
import com.dung.book_management.repository.BookRepository;
import com.dung.book_management.repository.CategoryRepository;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {
    @Mock
    BookRepository bookRepository;
    @Mock
    AuthorRepository authorRepository;
    @Mock
    CategoryRepository categoryRepository;

    @InjectMocks
    BookService bookService;

    @Test
    void delete_shouldThrowNotFound_whenBookDoesNotExist() {
        when(bookRepository.existsById(99L)).thenReturn(false);
        assertThrows(BookNotFoundException.class, () -> bookService.delete(99L));
        verify(bookRepository, never()).deleteById(99L);
    }

    @Test
    void delete_shouldCallDeleteById_whenBookExist() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        bookService.delete(1L);
        verify(bookRepository).deleteById(1L);
    }

    @Test
    void findById_shouldThrowNotFound_whenBookDoesNotExist() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> bookService.findById(99L));
    }

    @Test
    void findById_shouldFindBook() {
        Author author = new Author("Carol S.Dweck", "American", 1946);
        Book book = new Book("Mindset", author, 2006, "978-0345472328");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookResponse response = bookService.findById(1L);

        assertEquals("Mindset", response.title());
        assertEquals("Carol S.Dweck", response.authorName());
    }

    @Test
    void create_shouldThrowDuplicate_whenBookExists() {
        Author author = new Author("Carol S.Dweck", "American", 1946);
        BookRequest request = new BookRequest("Mindset", 1L, 2006, null, null);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookRepository.existsByTitleIgnoreCaseAndAuthorId("Mindset", author.getId())).thenReturn(true);
        assertThrows(DuplicateBookException.class, () -> bookService.create(request));
        verify(bookRepository, never()).save(any());

    }
}
