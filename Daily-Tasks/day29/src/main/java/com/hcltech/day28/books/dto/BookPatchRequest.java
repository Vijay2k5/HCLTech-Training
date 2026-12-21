package com.hcltech.day28.books.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookPatchRequest(
        @Pattern(regexp = ".*\\S.*") @Size(max = 20) String isbn,
        @Pattern(regexp = ".*\\S.*") @Size(max = 200) String title,
        @Pattern(regexp = ".*\\S.*") @Size(max = 120) String author,
        @Pattern(regexp = ".*\\S.*") @Size(max = 80) String category,
        Boolean available
) {
}
