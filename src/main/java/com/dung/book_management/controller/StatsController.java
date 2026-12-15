package com.dung.book_management.controller;

import com.dung.book_management.service.AuthorService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dung.book_management.dto.ApiResponse;
import com.dung.book_management.service.BookService;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@Tag(name = "Thống kê")
@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {
    private final AuthorService authorService;
    private final BookService bookService;

    public StatsController(BookService bookService, AuthorService authorService) {
        this.bookService = bookService;
        this.authorService = authorService;
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> count() {
        return ResponseEntity.ok(ApiResponse.success("Đếm số sách thành công", bookService.count()));
    }

    @GetMapping("/authors/count")
    public ResponseEntity<ApiResponse<Long>> countAuthor() {
        return ResponseEntity.ok(ApiResponse.success("Đếm thành công", authorService.count()));
    }

}
