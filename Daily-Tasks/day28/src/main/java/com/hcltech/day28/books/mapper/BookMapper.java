package com.hcltech.day28.books.mapper;

import com.hcltech.day28.books.dto.BookRequest;
import com.hcltech.day28.books.dto.BookResponse;
import com.hcltech.day28.books.model.Book;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class BookMapper {
    public Book toBook(Long id, BookRequest request) {
        return new Book(
                id,
                request.isbn().strip().toUpperCase(Locale.ROOT),
                request.title().strip(),
                request.author().strip(),
                request.category().strip(),
                request.available()
        );
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.id(),
                book.isbn(),
                book.title(),
                book.author(),
                book.category(),
                book.available()
        );
    }
}
