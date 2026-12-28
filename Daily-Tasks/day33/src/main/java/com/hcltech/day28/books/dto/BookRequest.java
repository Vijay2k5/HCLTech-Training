package com.hcltech.day28.books.dto;

import com.hcltech.day28.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @Schema(description = "ISBN-10 or ISBN-13 with a valid check digit.", example = "9780306406157",
                maxLength = 20)
        @NotBlank @Size(max = 20) @ValidIsbn String isbn,
        @Schema(description = "Book title.", example = "The Left Hand of Darkness", maxLength = 200)
        @NotBlank @Size(max = 200) String title,
        @Schema(description = "Author display name.", example = "Ursula K. Le Guin", maxLength = 120)
        @NotBlank @Size(max = 120) String author,
        @Schema(description = "Book category.", example = "Science Fiction", maxLength = 80)
        @NotBlank @Size(max = 80) String category,
        @Schema(description = "Whether the book is available.", example = "true")
        @NotNull Boolean available,
        @Schema(description = "Version returned by the API; supply when replacing an existing book.",
                example = "0", nullable = true)
        Long version
) {
}
