package com.dung.book_management.mapper;

import java.util.Set;

import com.dung.book_management.dto.request.BookRequest;
import com.dung.book_management.dto.response.BookResponse;
import com.dung.book_management.model.Author;
import com.dung.book_management.model.Book;
import com.dung.book_management.model.Category;

public final class BookMapper {
    private BookMapper() {

    }

    public static BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(),
                book.getAuthor().getId(), book.getAuthor().getName(), book.getPublishedYear(), book.getIsbn(),
                book.getCategories().stream().map(Category::getName).toList());
    }

    public static Book toEntity(BookRequest request, Author author, Set<Category> categories) {
        Book book = new Book(request.title(), author, request.publishedYear(), request.isbn());
        book.setCategories(categories);
        return book;
    }

    public static void updateEntity(Book book, BookRequest request, Author author, Set<Category> categories) {
        book.setTitle(request.title());
        book.setAuthor(author);
        book.setPublishedYear(request.publishedYear());
        book.setIsbn(request.isbn());
        book.setCategories(categories);
    }
}
