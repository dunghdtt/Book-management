package com.dung.book_management.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dung.book_management.dto.request.BookRequest;
import com.dung.book_management.dto.response.BookResponse;
import com.dung.book_management.model.Author;
import com.dung.book_management.model.Book;
import com.dung.book_management.model.Category;

class BookMapperTest {
    @Test
    void toResponse_shouldCopyTitleAndAuthorName() {
        Author author = new Author("Carol S.Dweck", "American", 1946);
        Book book = new Book("Mindset", author, 2006, "978-0345472328");

        BookResponse response = BookMapper.toResponse(book);

        assertEquals("Mindset", response.title());
        assertEquals("Carol S.Dweck", response.authorName());
        assertEquals(2006, response.publishedYear());
        assertNull(response.id());
        assertTrue(response.categoryNames().isEmpty());
    }

    @Test
    void toEntity_shouldCreateBookFromRequest() {
        Author author = new Author("Carol S.Dweck", "American", 1946);
        BookRequest request = new BookRequest("Mindset", 1L, 2006, null, null);

        Book book = BookMapper.toEntity(request, author, new HashSet<>());

        assertEquals("Mindset", book.getTitle());
        assertEquals(2006, book.getPublishedYear());
        assertEquals("Carol S.Dweck", book.getAuthor().getName());
    }

    @Test
    void updateEntity_shouldReplaceTitleAuthorAndCategories() {
        Author oldAuthor = new Author("Carol S.Dweck", "USA", 1975);
        Author newAuthor = new Author("J.K.Rowling", "England", 1965);
        Book book = new Book("Cu", oldAuthor, 2000, null); // sách cũ, chưa có thể loại

        Set<Category> categories = new HashSet<>();
        categories.add(new Category("Fantasy"));
        BookRequest request = new BookRequest("Moi", 2L, 2010, null, null);

        // Act
        BookMapper.updateEntity(book, request, newAuthor, categories);
        assertEquals("Moi", request.title());
        assertEquals("J.K.Rowling", book.getAuthor().getName());
        assertEquals(1, book.getCategories().size());
    }
}
