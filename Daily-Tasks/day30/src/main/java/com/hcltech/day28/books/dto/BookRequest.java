package com.hcltech.day28.books.dto;

import com.hcltech.day28.books.validation.ValidIsbn;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank @Size(max = 20) @ValidIsbn String isbn,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 120) String author,
        @NotBlank @Size(max = 80) String category,
        @NotNull Boolean available
) {
}
