package com.hcltech.day28.books.dto;

import com.hcltech.day28.books.validation.ValidIsbn;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookPatchRequest(
        @Pattern(regexp = ".*\\S.*") @Size(max = 20) @ValidIsbn String isbn,
        @Pattern(regexp = ".*\\S.*") @Size(max = 200) String title,
        @Pattern(regexp = ".*\\S.*") @Size(max = 120) String author,
        @Pattern(regexp = ".*\\S.*") @Size(max = 80) String category,
        Boolean available
) {
}
