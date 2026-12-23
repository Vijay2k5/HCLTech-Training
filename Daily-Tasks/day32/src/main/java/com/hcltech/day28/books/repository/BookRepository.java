package com.hcltech.day28.books.repository;

import com.hcltech.day28.books.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbnIgnoreCase(String isbn);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByAuthorIdOrderByIdAsc(Long authorId);

    @Query("""
            SELECT book FROM Book book
            WHERE (:author IS NULL OR LOWER(book.author) LIKE LOWER(CONCAT('%', :author, '%')))
              AND (:category IS NULL OR LOWER(book.category) = LOWER(:category))
              AND (:available IS NULL OR book.available = :available)
            ORDER BY book.id
            """)
    List<Book> search(@Param("author") String author,
                      @Param("category") String category,
                      @Param("available") Boolean available);
}
