package com.dung.book_management.exception;

public class DuplicateUsernameException extends RuntimeException {
    public DuplicateUsernameException(String username) {
        super("User name " + username + " da ton tai");
    }
}
