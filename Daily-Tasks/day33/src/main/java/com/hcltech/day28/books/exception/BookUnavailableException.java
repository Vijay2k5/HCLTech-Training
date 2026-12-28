package com.hcltech.day28.books.exception;

public class BookUnavailableException extends RuntimeException {
    public BookUnavailableException(Long id) {
        super("Book is not available to borrow: " + id);
    }
}
