package com.hcltech.day28.books.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "book")
public record BookResponse(
        Long id,
        Long authorId,
        String isbn,
        String title,
        String author,
        String category,
        boolean available
) {
}
