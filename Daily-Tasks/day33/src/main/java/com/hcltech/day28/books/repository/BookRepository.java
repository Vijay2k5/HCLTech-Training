package com.hcltech.day28.books.repository;

import com.hcltech.day28.books.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbnIgnoreCase(String isbn);

    List<Book> findByAuthor_DisplayNameContainingIgnoreCase(String author);

    List<Book> findByAuthor_IdOrderByIdAsc(Long authorId);

    @Query("""
            SELECT book FROM Book book
            WHERE (:author IS NULL OR LOWER(book.author.displayName) LIKE LOWER(CONCAT('%', :author, '%')))
              AND (:category IS NULL OR LOWER(book.category) = LOWER(:category))
              AND (:available IS NULL OR book.available = :available)
            ORDER BY book.id
            """)
    List<Book> search(@Param("author") String author,
                      @Param("category") String category,
                      @Param("available") Boolean available);

    @Query(value = """
            SELECT book FROM Book book JOIN FETCH book.author
            WHERE (:author IS NULL OR LOWER(book.author.displayName) LIKE LOWER(CONCAT('%', :author, '%')))
              AND (:category IS NULL OR LOWER(book.category) = LOWER(:category))
              AND (:available IS NULL OR book.available = :available)
            """,
            countQuery = """
                    SELECT COUNT(book) FROM Book book
                    WHERE (:author IS NULL OR LOWER(book.author.displayName) LIKE LOWER(CONCAT('%', :author, '%')))
                      AND (:category IS NULL OR LOWER(book.category) = LOWER(:category))
                      AND (:available IS NULL OR book.available = :available)
                    """)
    Page<Book> searchPage(@Param("author") String author,
                          @Param("category") String category,
                          @Param("available") Boolean available,
                          Pageable pageable);
}
