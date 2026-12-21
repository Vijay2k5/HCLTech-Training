package com.hcltech.day28.books.repository;

import com.hcltech.day28.books.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {
    Book save(Book book);

    List<Book> findAll();

    Optional<Book> findById(Long id);

    Optional<String> findAuthorNameById(Long authorId);

    void deleteById(Long id);

    void deleteAll();
}
