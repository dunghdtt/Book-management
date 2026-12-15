package com.dung.book_management.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import com.dung.book_management.dto.PageResponse;
import com.dung.book_management.dto.request.BookPatchRequest;
import com.dung.book_management.dto.request.BookRequest;
import com.dung.book_management.dto.response.BookResponse;
import com.dung.book_management.exception.AuthorNotFoundException;
import com.dung.book_management.exception.BookNotFoundException;
import com.dung.book_management.exception.CategoryNotFoundException;
import com.dung.book_management.exception.DuplicateBookException;
import com.dung.book_management.exception.InvalidPageException;
import com.dung.book_management.mapper.BookMapper;
import com.dung.book_management.model.Author;
import com.dung.book_management.model.Book;
import com.dung.book_management.model.Category;
import com.dung.book_management.repository.AuthorRepository;
import com.dung.book_management.repository.BookRepository;
import com.dung.book_management.repository.CategoryRepository;

@Service
public class BookService {
        private static final Logger log = LoggerFactory.getLogger(BookService.class);
        private final BookRepository bookRepository;
        private final AuthorRepository authorRepository;
        private final CategoryRepository categoryRepository;

        public BookService(BookRepository bookRepository, AuthorRepository authorRepository,
                        CategoryRepository categoryRepository) {
                this.bookRepository = bookRepository;
                this.authorRepository = authorRepository;
                this.categoryRepository = categoryRepository;
        }

        private Pageable createPageable(int page, int size, String sortBy, String direction) {
                if (page < 0) {
                        throw new InvalidPageException("page phai lon hon hoac bang 0");
                }
                if (size < 1) {
                        throw new InvalidPageException("size phai lon hon hoac bang 1");
                }
                Set<String> allowed = Set.of("id", "title", "author.name", "publishedYear");
                if (!allowed.contains(sortBy)) {
                        throw new InvalidPageException("sort by khong hop le: " + sortBy);
                }
                Sort sort = ("asc".equalsIgnoreCase(direction)) ? Sort.by(sortBy).ascending()
                                : Sort.by(sortBy).descending();
                return PageRequest.of(page, Math.min(size, 50), sort);
        }

        @Transactional(readOnly = true)
        public PageResponse<BookResponse> findAll(String keyword, Integer fromYear, Integer toYear,
                        String author, int page, int size, String sortBy, String direction) {
                log.debug("Tim sach: keyword={}, page={}", keyword, page);
                Pageable pageable = createPageable(page, size, sortBy, direction);
                Page<Book> bookPage = bookRepository.search(
                                blankToNull(keyword), blankToNull(author), fromYear, toYear, pageable);
                return PageResponse.from(bookPage.map(BookMapper::toResponse));
        }

        @Transactional(readOnly = true)
        public BookResponse findById(Long id) {
                return bookRepository.findById(id)
                                .map(BookMapper::toResponse)
                                .orElseThrow(() -> new BookNotFoundException(id));
        }

        @Transactional(readOnly = true)
        public List<BookResponse> findByAuthor(String author) {
                return bookRepository.findByAuthorNameIgnoreCase(author).stream()
                                .map(BookMapper::toResponse)
                                .toList();
        }

        private Set<Category> findCategories(Set<Long> ids) {
                if (ids == null || ids.isEmpty()) {
                        return new HashSet<>();
                }
                List<Category> found = categoryRepository.findAllById(ids);
                if (found.size() != ids.size()) {
                        throw new CategoryNotFoundException("Co the loai khong ton tai trong danh sach: " + ids);
                }
                return new HashSet<>(found);
        }

        @Transactional(readOnly = true)
        public Long count() {
                return bookRepository.count();
        }

        @Transactional
        public BookResponse create(BookRequest request) {
                log.debug("Nhan yeu cau tao sach: {}", request);

                Author author = findAuthor(request.authorId());
                Set<Category> categories = findCategories(request.categoryIds());
                if (existsByTitleAndAuthor(request.title(), author.getId()))
                        throw new DuplicateBookException(request.title(), author.getName());
                Book saved = bookRepository.save(BookMapper.toEntity(request, author, categories));

                log.info("Da tao sach id={}, title={}", saved.getId(), saved.getTitle());
                return BookMapper.toResponse(saved);
        }

        @Transactional
        public BookResponse update(Long id, BookRequest request) {
                Book book = bookRepository.findById(id)
                                .orElseThrow(() -> new BookNotFoundException(id));
                Author author = findAuthor(request.authorId());
                Set<Category> categories = findCategories(request.categoryIds());
                BookMapper.updateEntity(book, request, author, categories);
                return BookMapper.toResponse(book);
        }

        @Transactional
        public void delete(Long id) {
                if (!bookRepository.existsById(id)) {
                        throw new BookNotFoundException(id);
                }
                log.info("Da xoa sach: id={}", id);
                bookRepository.deleteById(id);
        }

        public boolean existsByTitleAndAuthor(String title, Long authorId) {
                return bookRepository.existsByTitleIgnoreCaseAndAuthorId(title, authorId);
        }

        private String blankToNull(String value) {
                return (value == null || value.isBlank()) ? null : value.trim();
        }

        private Author findAuthor(Long authorId) {
                return authorRepository.findById(authorId).orElseThrow(() -> new AuthorNotFoundException(authorId));
        }

        @Transactional(readOnly = true)
        public PageResponse<BookResponse> getBooksPaged(int page, int size) {
                Pageable pageable = createPageable(page, size, "id", "asc");
                Page<Book> bookPage = bookRepository.findAll(pageable);
                return PageResponse.from(bookPage.map(BookMapper::toResponse));
        }

        @Transactional
        public BookResponse patch(Long id, BookPatchRequest request) {
                Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
                if (request.title() != null)
                        book.setTitle(request.title().trim());
                if (request.publishedYear() != null)
                        book.setPublishedYear(request.publishedYear());
                if (request.isbn() != null)
                        book.setIsbn(request.isbn());
                return BookMapper.toResponse(book);

        }
}
