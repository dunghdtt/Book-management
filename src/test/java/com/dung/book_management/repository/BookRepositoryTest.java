package com.dung.book_management.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.dung.book_management.model.Author;
import com.dung.book_management.model.Book;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookRepositoryTest {

    @Autowired
    BookRepository bookRepository;
    @Autowired
    AuthorRepository authorRepository;

    @Test
    void search_shouldFindByKeyword_ignoringCase() {
        // Arrange: nhập hàng mẫu vào kho thật
        Author author = authorRepository.save(new Author("Zz Test Author", "VN", 1990));
        bookRepository.save(new Book("Zz Spring Testing Book", author, 2020, null));
        bookRepository.save(new Book("Zz Cooking Book", author, 2021, null));

        // Act: tìm bằng chữ thường
        Page<Book> result = bookRepository.search(
                "zz spring testing", null, null, null, PageRequest.of(0, 10));

        // Assert
        assertEquals(1, result.getTotalElements());
        assertEquals("Zz Spring Testing Book", result.getContent().get(0).getTitle());
        assertNotNull(author.getId());
    }

    @Test
    void search_shouldFilterByAuthorAndFromYear() {
        Author author = authorRepository.save(new Author("Zz Test Author", "VN", 1990));
        bookRepository.save(new Book("Zz Spring Testing Book", author, 2020, null));
        bookRepository.save(new Book("Zz Cooking Book", author, 2021, null));

        Page<Book> result = bookRepository.search(
                null, "zz test author", 2021, null, PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertEquals("Zz Cooking Book", result.getContent().get(0).getTitle());

    }

    @Test
    void existsByTitleIgnoreCaseAndAuthorId_shouldCheckTitleAndAuthor() {
        Author author = authorRepository.save(new Author("Zz Test Author", "VN", 1990));
        Author otherAuthor = authorRepository.save(new Author("Zz Cooking Author", "USA", 2000));
        bookRepository.save(new Book("Zz Cooking Book", author, 2021, null));

        boolean existsForAuthor = bookRepository.existsByTitleIgnoreCaseAndAuthorId("zz cooking book", author.getId());
        boolean existsForOther = bookRepository.existsByTitleIgnoreCaseAndAuthorId("zz cooking book",
                otherAuthor.getId());

        assertTrue(existsForAuthor);
        assertFalse(existsForOther);
    }

}