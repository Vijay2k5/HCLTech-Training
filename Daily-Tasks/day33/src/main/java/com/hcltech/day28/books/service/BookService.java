package com.hcltech.day28.books.service;

import com.hcltech.day28.books.dto.BookPatchRequest;
import com.hcltech.day28.books.dto.BookRequest;
import com.hcltech.day28.books.dto.BookResponse;
import com.hcltech.day28.books.exception.AuthorNotFoundException;
import com.hcltech.day28.books.exception.BookUnavailableException;
import com.hcltech.day28.books.exception.BookNotFoundException;
import com.hcltech.day28.books.exception.DuplicateIsbnException;
import com.hcltech.day28.books.exception.BookVersionConflictException;
import com.hcltech.day28.books.mapper.BookMapper;
import com.hcltech.day28.books.model.Author;
import com.hcltech.day28.books.model.Book;
import com.hcltech.day28.books.repository.AuthorRepository;
import com.hcltech.day28.books.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
                ? repository.findByAuthor_DisplayNameContainingIgnoreCase(authorFilter)
                : repository.search(authorFilter, categoryFilter, available);
        return books.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> searchPage(String author, String category, Boolean available, Pageable pageable) {
        return repository.searchPage(normalizeFilter(author), normalizeFilter(category), available, pageable)
                .map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) {
        return mapper.toResponse(findBook(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        Book book = mapper.toBook(null, request);
        ensureUniqueIsbn(book.getIsbn(), null);
        book.setAuthor(getOrCreateAuthor(request.author().strip()));
        return mapper.toResponse(repository.save(book));
    }

    @Transactional
    public BookResponse replace(Long id, BookRequest request) {
        Book book = findBook(id);
        ensureVersion(book, request.version());
        String isbn = request.isbn().strip().toUpperCase(Locale.ROOT);
        ensureUniqueIsbn(isbn, id);
        book.setIsbn(isbn);
        book.setTitle(request.title().strip());
        book.setCategory(request.category().strip());
        book.setAvailable(request.available());
        book.setAuthor(getOrCreateAuthor(request.author().strip()));
        return mapper.toResponse(repository.saveAndFlush(book));
    }

    @Transactional
    public BookResponse patch(Long id, BookPatchRequest request) {
        Book book = findBook(id);
        ensureVersion(book, request.version());
        if (request.isbn() != null) {
            book.setIsbn(request.isbn().strip().toUpperCase(Locale.ROOT));
        }
        if (request.title() != null) {
            book.setTitle(request.title().strip());
        }
        if (request.category() != null) {
            book.setCategory(request.category().strip());
        }
        if (request.available() != null) {
            book.setAvailable(request.available());
        }
        if (request.author() != null) {
            book.setAuthor(getOrCreateAuthor(request.author().strip()));
        }
        ensureUniqueIsbn(book.getIsbn(), id);
        return mapper.toResponse(repository.saveAndFlush(book));
    }

    @Transactional
    public BookResponse borrow(Long id, Long expectedVersion) {
        Book book = findBook(id);
        ensureVersion(book, expectedVersion);
        if (!book.isAvailable()) {
            throw new BookUnavailableException(id);
        }
        book.setAvailable(false);
        return mapper.toResponse(repository.saveAndFlush(book));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByAuthorId(Long authorId) {
        if (!authorRepository.existsById(authorId)) {
            throw new AuthorNotFoundException(authorId);
        }
        return repository.findByAuthor_IdOrderByIdAsc(authorId).stream()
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

    private void ensureVersion(Book book, Long expectedVersion) {
        if (expectedVersion != null && !expectedVersion.equals(book.getVersion())) {
            throw new BookVersionConflictException(book.getId(), expectedVersion, book.getVersion());
        }
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
