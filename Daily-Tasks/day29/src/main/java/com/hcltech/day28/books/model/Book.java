package com.hcltech.day28.books.model;

public record Book(
        Long id,
        Long authorId,
        String isbn,
        String title,
        String author,
        String category,
        boolean available
) {
}
