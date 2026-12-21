package com.hcltech.day28.books.service;

import com.hcltech.day28.books.dto.BookPatchRequest;
import com.hcltech.day28.books.dto.BookRequest;
import com.hcltech.day28.books.dto.BookResponse;
import com.hcltech.day28.books.exception.AuthorNotFoundException;
import com.hcltech.day28.books.exception.BookNotFoundException;
import com.hcltech.day28.books.mapper.BookMapper;
import com.hcltech.day28.books.model.Book;
import com.hcltech.day28.books.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class BookService {
    private final BookRepository repository;
    private final BookMapper mapper;

    public BookService(BookRepository repository, BookMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<BookResponse> search(String author, String category, Boolean available) {
        return repository.findAll().stream()
                .filter(book -> author == null || author.isBlank()
                        || book.author().toLowerCase(Locale.ROOT).contains(author.strip().toLowerCase(Locale.ROOT)))
                .filter(book -> category == null || category.isBlank()
                        || book.category().equalsIgnoreCase(category.strip()))
                .filter(book -> available == null || book.available() == available)
                .map(mapper::toResponse)
                .toList();
    }

    public BookResponse getById(Long id) {
        return mapper.toResponse(findBook(id));
    }

    public BookResponse create(BookRequest request) {
        return mapper.toResponse(repository.save(mapper.toBook(null, request)));
    }

    public BookResponse replace(Long id, BookRequest request) {
        findBook(id);
        return mapper.toResponse(repository.save(mapper.toBook(id, request)));
    }

    public BookResponse patch(Long id, BookPatchRequest request) {
        Book existing = findBook(id);
        return mapper.toResponse(repository.save(mapper.toPatchedBook(existing, request)));
    }

    public List<BookResponse> getBooksByAuthorId(Long authorId) {
        repository.findAuthorNameById(authorId)
                .orElseThrow(() -> new AuthorNotFoundException(authorId));
        return repository.findAll().stream()
                .filter(book -> book.authorId().equals(authorId))
                .map(mapper::toResponse)
                .toList();
    }

    public void delete(Long id) {
        findBook(id);
        repository.deleteById(id);
    }

    private Book findBook(Long id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }
}
