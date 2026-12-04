package com.dung.book_management.exception;

public class DuplicateCategoryException extends RuntimeException {
    public DuplicateCategoryException(String name) {
        super("The loai: " + name + " da ton tai");
    }

}