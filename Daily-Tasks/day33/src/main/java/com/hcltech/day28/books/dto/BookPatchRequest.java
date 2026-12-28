package com.hcltech.day28.books.dto;

import com.hcltech.day28.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookPatchRequest(
        @Schema(description = "Optional ISBN replacement; must have a valid ISBN-10 or ISBN-13 check digit.",
                example = "9780306406157", nullable = true, maxLength = 20)
        @Pattern(regexp = ".*\\S.*") @Size(max = 20) @ValidIsbn String isbn,
        @Schema(description = "Optional replacement title.", example = "The Left Hand of Darkness (Revised)",
                nullable = true, maxLength = 200)
        @Pattern(regexp = ".*\\S.*") @Size(max = 200) String title,
        @Schema(description = "Optional replacement author.", example = "Ursula K. Le Guin",
                nullable = true, maxLength = 120)
        @Pattern(regexp = ".*\\S.*") @Size(max = 120) String author,
        @Schema(description = "Optional replacement category.", example = "Science Fiction",
                nullable = true, maxLength = 80)
        @Pattern(regexp = ".*\\S.*") @Size(max = 80) String category,
        @Schema(description = "Optional availability replacement.", example = "false", nullable = true)
        Boolean available,
        @Schema(description = "Version returned by the API; stale versions are rejected.",
                example = "0", nullable = true)
        Long version
) {
}
