package com.hcltech.day28.books.service;

import com.hcltech.day28.books.dto.BookPatchRequest;
import com.hcltech.day28.books.dto.BookRequest;
import com.hcltech.day28.books.dto.BookResponse;
import com.hcltech.day28.books.exception.AuthorNotFoundException;
import com.hcltech.day28.books.exception.BookNotFoundException;
import com.hcltech.day28.books.exception.DuplicateIsbnException;
import com.hcltech.day28.books.mapper.BookMapper;
import com.hcltech.day28.books.model.Author;
import com.hcltech.day28.books.model.Book;
import com.hcltech.day28.books.repository.AuthorRepository;
import com.hcltech.day28.books.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class BookService {
    private final BookRepository repository;
    private final AuthorRepository authorRepository;
    private final BookMapper mapper;

    public BookService(BookRepository repository, AuthorRepository authorRepository, BookMapper mapper) {
        this.repository = repository;
        this.authorRepository = authorRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> search(String author, String category, Boolean available) {
        String authorFilter = normalizeFilter(author);
        String categoryFilter = normalizeFilter(category);
        List<Book> books = categoryFilter == null && available == null && authorFilter != null
                ? repository.findByAuthorContainingIgnoreCase(authorFilter)
                : repository.search(authorFilter, categoryFilter, available);
        return books.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) {
        return mapper.toResponse(findBook(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        Book book = mapper.toBook(null, request);
        ensureUniqueIsbn(book.getIsbn(), null);
        book.setAuthorId(getOrCreateAuthor(book.getAuthor()).getId());
        return mapper.toResponse(repository.save(book));
    }

    @Transactional
    public BookResponse replace(Long id, BookRequest request) {
        findBook(id);
        Book book = mapper.toBook(id, request);
        ensureUniqueIsbn(book.getIsbn(), id);
        book.setAuthorId(getOrCreateAuthor(book.getAuthor()).getId());
        return mapper.toResponse(repository.save(book));
    }

    @Transactional
    public BookResponse patch(Long id, BookPatchRequest request) {
        Book existing = findBook(id);
        Book book = mapper.toPatchedBook(existing, request);
        ensureUniqueIsbn(book.getIsbn(), id);
        book.setAuthorId(getOrCreateAuthor(book.getAuthor()).getId());
        return mapper.toResponse(repository.save(book));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByAuthorId(Long authorId) {
        if (!authorRepository.existsById(authorId)) {
            throw new AuthorNotFoundException(authorId);
        }
        return repository.findByAuthorIdOrderByIdAsc(authorId).stream()
                .map(mapper::toResponse).toList();
    }

    @Transactional
    public void delete(Long id) {
        findBook(id);
        repository.deleteById(id);
    }

    private Book findBook(Long id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    private Author getOrCreateAuthor(String displayName) {
        String normalizedName = displayName.toLowerCase(Locale.ROOT);
        return authorRepository.findByNormalizedName(normalizedName)
                .orElseGet(() -> authorRepository.save(new Author(displayName, normalizedName)));
    }

    private void ensureUniqueIsbn(String isbn, Long currentBookId) {
        repository.findByIsbnIgnoreCase(isbn)
                .filter(existing -> !existing.getId().equals(currentBookId))
                .ifPresent(existing -> {
                    throw new DuplicateIsbnException(isbn);
                });
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
