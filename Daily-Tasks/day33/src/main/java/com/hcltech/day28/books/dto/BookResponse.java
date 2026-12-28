package com.hcltech.day28.books.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.v3.oas.annotations.media.Schema;

@JacksonXmlRootElement(localName = "book")
@Schema(name = "Book", description = "Book representation returned by the API.")
public record BookResponse(
        @Schema(description = "Unique book ID.", example = "1")
        Long id,
        @Schema(description = "Author ID used by the nested author-books resource.", example = "1")
        Long authorId,
        @Schema(description = "ISBN-10 or ISBN-13.", example = "9780306406157")
        String isbn,
        @Schema(description = "Book title.", example = "The Left Hand of Darkness")
        String title,
        @Schema(description = "Author display name.", example = "Ursula K. Le Guin")
        String author,
        @Schema(description = "Book category.", example = "Science Fiction")
        String category,
        @Schema(description = "Whether the book is available.", example = "true")
        boolean available,
        @Schema(description = "Optimistic-lock version for conditional updates.", example = "0")
        Long version
) {
}
