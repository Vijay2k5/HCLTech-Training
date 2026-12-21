package com.hcltech.day28.books.repository;

import com.hcltech.day28.books.exception.DuplicateIsbnException;
import com.hcltech.day28.books.model.Book;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBookRepository implements BookRepository {
    private final ConcurrentMap<Long, Book> books = new ConcurrentHashMap<>();
    private final Map<String, Long> authorIdsByName = new HashMap<>();
    private final Map<Long, String> authorNamesById = new HashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);
    private final AtomicLong nextAuthorId = new AtomicLong(1);

    @Override
    public synchronized Book save(Book book) {
        Long id = (book.id() == null) ? nextId.getAndIncrement() : book.id();
        boolean duplicateIsbn = books.values().stream()
                .anyMatch(existing -> !existing.id().equals(id)
                        && existing.isbn().equalsIgnoreCase(book.isbn()));
        if (duplicateIsbn) {
            throw new DuplicateIsbnException(book.isbn());
        }

        String normalizedAuthor = book.author().toLowerCase(Locale.ROOT);
        Long authorId = authorIdsByName.computeIfAbsent(normalizedAuthor, name -> {
            long newId = nextAuthorId.getAndIncrement();
            authorNamesById.put(newId, book.author());
            return newId;
        });
        Book saved = new Book(id, authorId, book.isbn(), book.title(), book.author(), book.category(), book.available());
        books.put(id, saved);
        return saved;
    }

    @Override
    public List<Book> findAll() {
        return books.values().stream()
                .sorted(Comparator.comparing(Book::id))
                .toList();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public synchronized Optional<String> findAuthorNameById(Long authorId) {
        return Optional.ofNullable(authorNamesById.get(authorId));
    }

    @Override
    public void deleteById(Long id) {
        books.remove(id);
    }

    @Override
    public synchronized void deleteAll() {
        books.clear();
        authorIdsByName.clear();
        authorNamesById.clear();
        nextId.set(1);
        nextAuthorId.set(1);
    }
}
