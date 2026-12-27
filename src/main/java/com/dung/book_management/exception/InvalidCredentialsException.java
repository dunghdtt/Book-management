package com.dung.book_management.exception;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Sai username hoac mat khau");
    }
}