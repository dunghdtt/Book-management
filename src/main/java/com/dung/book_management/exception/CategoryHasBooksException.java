package com.dung.book_management.exception;

public class CategoryHasBooksException extends RuntimeException {
    public CategoryHasBooksException(Long id) {
        super("Khong the xoa the loai co id " + id + " vi van con sach");
    }
}
