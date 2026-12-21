package com.hcltech.day28.books.mapper;

import com.hcltech.day28.books.dto.BookRequest;
import com.hcltech.day28.books.dto.BookPatchRequest;
import com.hcltech.day28.books.dto.BookResponse;
import com.hcltech.day28.books.model.Book;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class BookMapper {
    public Book toBook(Long id, BookRequest request) {
        return new Book(
                id,
                null,
                request.isbn().strip().toUpperCase(Locale.ROOT),
                request.title().strip(),
                request.author().strip(),
                request.category().strip(),
                request.available()
        );
    }

    public Book toPatchedBook(Book existing, BookPatchRequest request) {
        return new Book(
                existing.id(),
                existing.authorId(),
                request.isbn() == null ? existing.isbn() : request.isbn().strip().toUpperCase(Locale.ROOT),
                request.title() == null ? existing.title() : request.title().strip(),
                request.author() == null ? existing.author() : request.author().strip(),
                request.category() == null ? existing.category() : request.category().strip(),
                request.available() == null ? existing.available() : request.available()
        );
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.id(),
                book.authorId(),
                book.isbn(),
                book.title(),
                book.author(),
                book.category(),
                book.available()
        );
    }
}
