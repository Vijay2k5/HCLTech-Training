package com.hcltech.day28.books.exception;

public class BookVersionConflictException extends RuntimeException {
    public BookVersionConflictException(Long id, Long expected, Long actual) {
        super("Book " + id + " has version " + actual + "; version " + expected + " is stale.");
    }
}
