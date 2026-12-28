package com.hcltech.day28.books.repository;

import com.hcltech.day28.books.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByNormalizedName(String normalizedName);
}
