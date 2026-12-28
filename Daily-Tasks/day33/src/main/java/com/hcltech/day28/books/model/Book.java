package com.hcltech.day28.books.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false)
    private boolean available;

    @Version
    @Column(nullable = false)
    private Long version;

    protected Book() {
    }

    public Book(Long id, String isbn, String title, String category, boolean available) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.category = category;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public Long getAuthorId() {
        return author.getId();
    }

    public Author getAuthorEntity() {
        return author;
    }

    public String getAuthor() {
        return author.getDisplayName();
    }

    public void setAuthor(Author author) {
        if (this.author != null && this.author != author) {
            this.author.removeBook(this);
        }
        this.author = author;
        if (author != null && !author.getBooks().contains(this)) {
            author.getBooks().add(this);
        }
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean isAvailable() {
        return available;
    }

    public Long getVersion() {
        return version;
    }
}
