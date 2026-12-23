package com.hcltech.day28.books.docs;

import com.hcltech.day28.books.exception.FieldErrorDetail;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "ProblemDetail", description = "RFC 7807 error response with optional validation field errors.")
public record ApiProblemDetail(
        @Schema(description = "URI reference identifying the problem type.", example = "about:blank")
        String type,
        @Schema(description = "Short, human-readable summary.", example = "Validation failed")
        String title,
        @Schema(description = "HTTP status code.", example = "400")
        Integer status,
        @Schema(description = "Human-readable explanation specific to this occurrence.",
                example = "Request validation failed")
        String detail,
        @Schema(description = "URI reference identifying this occurrence.", example = "/api/v1/books")
        String instance,
        @Schema(description = "Validation failures keyed by request field.")
        List<FieldErrorDetail> errors
) {
}
