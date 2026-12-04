package com.dung.book_management.exception;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(Long id) {
        super("Khong tim thay the loai co id " + id);
    }

    public CategoryNotFoundException(String message) {
        super(message);
    }
}
