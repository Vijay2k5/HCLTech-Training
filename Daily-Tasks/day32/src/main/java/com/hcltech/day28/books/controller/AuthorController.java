package com.hcltech.day28.books.controller;

import com.hcltech.day28.books.dto.BookResponse;
import com.hcltech.day28.books.docs.ApiExamples;
import com.hcltech.day28.books.docs.ApiProblemDetail;
import com.hcltech.day28.books.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/authors")
@Tag(name = "Authors", description = "Retrieve books associated with an author.")
public class AuthorController {
    private final BookService bookService;

    public AuthorController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping(value = "/{authorId}/books",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "List books by author",
            description = "Returns all books associated with an author ID in JSON or XML.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books associated with the author.",
                    content = {
                            @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    array = @ArraySchema(schema = @Schema(implementation = BookResponse.class)),
                                    examples = @ExampleObject(name = "Author books JSON", value = ApiExamples.BOOK_LIST)),
                            @Content(mediaType = MediaType.APPLICATION_XML_VALUE,
                                    examples = @ExampleObject(name = "Author books XML",
                                            value = ApiExamples.BOOK_LIST_XML))
                    }),
            @ApiResponse(responseCode = "400", description = "Author ID must be numeric.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Invalid author ID",
                                    value = ApiExamples.INVALID_AUTHOR_ID_PROBLEM))),
            @ApiResponse(responseCode = "404", description = "Author does not exist.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Author not found",
                                    value = ApiExamples.AUTHOR_NOT_FOUND_PROBLEM)))
    })
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(
            @Parameter(description = "Author ID from a book representation.", example = "1")
            @PathVariable Long authorId) {
        return ResponseEntity.ok(bookService.getBooksByAuthorId(authorId));
    }
}
