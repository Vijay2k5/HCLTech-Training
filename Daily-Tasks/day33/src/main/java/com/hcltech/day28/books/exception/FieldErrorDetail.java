package com.hcltech.day28.books.exception;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A single request field validation failure.")
public record FieldErrorDetail(
        @Schema(description = "Name of the invalid request field.", example = "isbn")
        String field,
        @Schema(description = "Validation constraint that was not satisfied.",
                example = "must be a valid ISBN-10 or ISBN-13")
        String message
) {
}
