package com.dung.book_management;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.dung.book_management.model.Author;
import com.dung.book_management.model.Book;
import com.dung.book_management.repository.AuthorRepository;
import com.dung.book_management.repository.BookRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class BookIntegrationTest {
        @Autowired
        MockMvc mockMvc;
        @Autowired
        AuthorRepository authorRepository;
        @Autowired
        BookRepository bookRepository;

        @Test
        void createBook_shouldReturn201_andSaveToDatabases() throws Exception {
                Author author = authorRepository.save(new Author("Zz Integration Author", "VN", 1999));
                String body = """
                                    {"title": "Zz Integration Book", "authorId": %d, "publishedYear": 2020}
                                """.formatted(author.getId());
                mockMvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.data.authorName").value("Zz Integration Author"));

                assertTrue(bookRepository.existsByTitleIgnoreCaseAndAuthorId("Zz Integration Book", author.getId()));
        }

        @Test
        void createBook_shouldReturn409_whenPostedTwice() throws Exception {
                Author author = authorRepository.save(new Author("Zz Integration Author", "VN", 1990));
                String body = """
                                {"title": "Zz Integration Book", "authorId": %d, "publishedYear": 2020}
                                """.formatted(author.getId());

                mockMvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(body))
                                .andExpect(status().isCreated());
                mockMvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(body))
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.success").value(false));
        }

        @Test
        void getAll_shouldReturn400_whenPageIsNegative() throws Exception {
                // Không cần Arrange

                mockMvc.perform(get("/api/v1/books?page=-1"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.success").value(false));
        }

        @Test
        void deleteAuthor_shouldReturn409_whenAuthorHasBooks() throws Exception {
                // Arrange
                Author author = authorRepository.save(new Author("Zz Test Author", "VN", 1990));
                bookRepository.save(new Book("Zz Spring Testing Book", author, 2020, null));

                // Act + Assert
                mockMvc.perform(delete("/api/v1/authors/" + author.getId()))
                                .andExpect(status().isConflict());
        }

        @Test
        void patchBook_shouldReturn400_whenYearTooSmall() throws Exception {
                // Arrange
                Author author = authorRepository.save(new Author("Zz Test Author", "VN", 1990));
                Book book = bookRepository.save(new Book("Zz Spring Testing Book", author, 2020, null));

                // Act + Assert
                mockMvc.perform(patch("/api/v1/books/" + book.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {"publishedYear": 1000}
                                                """))
                                .andExpect(status().isBadRequest());
        }
}
