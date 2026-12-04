package com.dung.book_management.dto.response;

import java.util.List;

public record BookResponse(Long id, String title, Long authorId, String authorName, int publishedYear, String isbn,
        List<String> categoryNames) {

}
