package com.hcltech.day28.books.exception;

public class AuthorNotFoundException extends RuntimeException {
    public AuthorNotFoundException(Long authorId) {
        super("Author not found: " + authorId);
    }
}
