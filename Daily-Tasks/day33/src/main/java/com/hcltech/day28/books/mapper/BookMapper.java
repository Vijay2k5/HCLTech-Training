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
                request.category().strip(),
                request.available()
        );
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getAuthorId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                book.isAvailable(),
                book.getVersion()
        );
    }
}
