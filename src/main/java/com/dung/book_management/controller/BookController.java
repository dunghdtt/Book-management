package com.dung.book_management.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dung.book_management.dto.ApiResponse;
import com.dung.book_management.dto.PageResponse;
import com.dung.book_management.dto.request.BookPatchRequest;
import com.dung.book_management.dto.request.BookRequest;
import com.dung.book_management.dto.response.BookResponse;
import com.dung.book_management.service.BookService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@Tag(name = "Sách", description = "Quản lý sách: tìm kiếm, thêm, xóa, sửa")
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

        private final BookService bookService;

        public BookController(BookService bookService) {
                this.bookService = bookService;
        }

        @GetMapping
        public ResponseEntity<ApiResponse<PageResponse<BookResponse>>> getAll(
                        @RequestParam(required = false) String keyword,
                        @RequestParam(required = false) Integer fromYear,
                        @RequestParam(required = false) Integer toYear,
                        @RequestParam(required = false) String author,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "5") int size,
                        @RequestParam(defaultValue = "id") String sortBy,
                        @RequestParam(defaultValue = "asc") String direction) {
                PageResponse<BookResponse> books = bookService.findAll(keyword, fromYear, toYear, author, page, size,
                                sortBy, direction);
                return ResponseEntity.ok(ApiResponse.success("Lấy danh sách sách thành công", books));
        }

        @Operation(summary = "Lấy một cuốn sách theo id", operationId = "getBookById")
        @ApiResponses({
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tìm thấy"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không có sách với id này")
        })

        @GetMapping("/{id}")
        public ResponseEntity<ApiResponse<BookResponse>> getById(@PathVariable Long id) {
                BookResponse book = bookService.findById(id);
                return ResponseEntity.ok(ApiResponse.success("Lấy sách thành công", book));// 200
        }

        @GetMapping("/author/{author}")
        public ResponseEntity<ApiResponse<List<BookResponse>>> getByAuthor(@PathVariable String author) {
                List<BookResponse> books = bookService.findByAuthor(author);
                return ResponseEntity.ok(ApiResponse.success("Lấy sách theo tác giả thành công", books));
        }

        @PostMapping
        public ResponseEntity<ApiResponse<BookResponse>> create(@Valid @RequestBody BookRequest request) {
                BookResponse saved = bookService.create(request);
                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(ApiResponse.success("Thêm sách thành công", saved));// 201
        }

        @PutMapping("/{id}")
        public ResponseEntity<ApiResponse<BookResponse>> update(@PathVariable Long id,
                        @Valid @RequestBody BookRequest request) {
                BookResponse updated = bookService.update(id, request);
                return ResponseEntity.ok(ApiResponse.success("Cập nhật sách thành công", updated));// 200
        }

        @Operation(summary = "Xóa cuốn sách theo Id", operationId = "deleteBook")
        @ApiResponses({
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Xóa thành công"),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy sách để xóa")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable Long id) {
                bookService.delete(id);
                return ResponseEntity.noContent().build();// 204
        }

        @GetMapping("/paged")
        public ResponseEntity<ApiResponse<PageResponse<BookResponse>>> getPaged(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "5") int size) {
                PageResponse<BookResponse> books = bookService.getBooksPaged(page, size);
                return ResponseEntity.ok(ApiResponse.success("Lấy danh sách sách thành công", books));
        }

        @PatchMapping("/{id}")
        public ResponseEntity<ApiResponse<BookResponse>> patch(@PathVariable Long id,
                        @Valid @RequestBody BookPatchRequest request) {
                BookResponse updated = bookService.patch(id, request);
                return ResponseEntity.ok(ApiResponse.success("Cập nhật một phần sách thành công", updated));
        }
}
