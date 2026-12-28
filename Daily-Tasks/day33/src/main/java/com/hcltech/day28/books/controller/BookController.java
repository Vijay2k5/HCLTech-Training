package com.hcltech.day28.books.controller;

import com.hcltech.day28.books.dto.BookRequest;
import com.hcltech.day28.books.dto.BookPatchRequest;
import com.hcltech.day28.books.dto.BookResponse;
import com.hcltech.day28.books.docs.ApiExamples;
import com.hcltech.day28.books.docs.ApiProblemDetail;
import com.hcltech.day28.books.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
@Tag(name = "Books", description = "Create, retrieve, search, update, and delete books.")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Search books",
            description = "Returns all books, optionally filtered by author, category, and availability.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching books.",
                    content = {
                            @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    array = @ArraySchema(schema = @Schema(implementation = BookResponse.class)),
                                    examples = @ExampleObject(name = "JSON books", value = ApiExamples.BOOK_LIST)),
                            @Content(mediaType = MediaType.APPLICATION_XML_VALUE,
                                    examples = @ExampleObject(name = "XML books", value = ApiExamples.BOOK_LIST_XML))
                    }),
            @ApiResponse(responseCode = "400", description = "Invalid availability filter.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Invalid filter",
                                    value = ApiExamples.INVALID_FILTER_PROBLEM)))
    })
    public ResponseEntity<List<BookResponse>> searchBooks(
            @Parameter(description = "Case-insensitive author substring.", example = "ursula")
            @RequestParam(required = false) String author,
            @Parameter(description = "Case-insensitive exact category.", example = "Science Fiction")
            @RequestParam(required = false) String category,
            @Parameter(description = "Filter by availability.", example = "true")
            @RequestParam(required = false) Boolean available) {
        return ResponseEntity.ok(bookService.search(author, category, available));
    }

    @GetMapping(value = "/page", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Search books with pagination",
            description = "Returns a sorted page of matching books. Use page, size, and sort query parameters.")
    public ResponseEntity<PagedModel<BookResponse>> searchBooksPage(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean available,
            @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(new PagedModel<>(bookService.searchPage(author, category, available, pageable)));
    }

    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Get a book", description = "Returns one book by its numeric ID as JSON or XML.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found.",
                    content = {
                            @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = BookResponse.class),
                                    examples = @ExampleObject(name = "Book JSON", value = ApiExamples.BOOK)),
                            @Content(mediaType = MediaType.APPLICATION_XML_VALUE,
                                    examples = @ExampleObject(name = "Book XML", value = ApiExamples.BOOK_XML))
                    }),
            @ApiResponse(responseCode = "400", description = "Book ID must be numeric.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Invalid ID",
                                    value = ApiExamples.INVALID_BOOK_ID_PROBLEM))),
            @ApiResponse(responseCode = "404", description = "Book does not exist.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Not found", value = ApiExamples.NOT_FOUND_PROBLEM)))
    })
    public ResponseEntity<BookResponse> getBook(
            @Parameter(description = "Book ID.", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(bookService.getById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(
            summary = "Create a book",
            description = "Creates a book and returns its representation. ISBN-10 and ISBN-13 check digits are validated.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Complete book representation.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookRequest.class),
                            examples = @ExampleObject(name = "New book", value = ApiExamples.BOOK_REQUEST))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created.",
                    headers = @Header(name = "Location", description = "URI of the created book.",
                            schema = @Schema(type = "string", example = "/api/v1/books/1")),
                    content = {
                            @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = BookResponse.class),
                                    examples = @ExampleObject(name = "Created book", value = ApiExamples.BOOK)),
                            @Content(mediaType = MediaType.APPLICATION_XML_VALUE,
                                    examples = @ExampleObject(name = "Created book XML", value = ApiExamples.BOOK_XML))
                    }),
            @ApiResponse(responseCode = "400", description = "Invalid book fields or malformed JSON.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = {
                                    @ExampleObject(name = "Field validation", value = ApiExamples.VALIDATION_PROBLEM),
                                    @ExampleObject(name = "Malformed JSON",
                                            value = ApiExamples.MALFORMED_JSON_PROBLEM)
                            })),
            @ApiResponse(responseCode = "409", description = "ISBN is already used by another book.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Duplicate ISBN",
                                    value = ApiExamples.DUPLICATE_ISBN_PROBLEM)))
    })
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest request) {
        BookResponse created = bookService.create(request);
        URI location = URI.create("/api/v1/books/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(
            summary = "Replace a book",
            description = "Replaces all editable fields of the identified book.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Complete replacement representation.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookRequest.class),
                            examples = @ExampleObject(name = "Replacement book", value = ApiExamples.BOOK_REQUEST))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book replaced.",
                    content = {
                            @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = BookResponse.class),
                                    examples = @ExampleObject(name = "Updated book", value = ApiExamples.BOOK)),
                            @Content(mediaType = MediaType.APPLICATION_XML_VALUE,
                                    examples = @ExampleObject(name = "Updated book XML", value = ApiExamples.BOOK_XML))
                    }),
            @ApiResponse(responseCode = "400", description = "Invalid replacement fields or malformed JSON.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Validation errors",
                                    value = ApiExamples.VALIDATION_PROBLEM))),
            @ApiResponse(responseCode = "404", description = "Book does not exist.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Not found", value = ApiExamples.NOT_FOUND_PROBLEM))),
            @ApiResponse(responseCode = "409", description = "ISBN is already used by another book.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Duplicate ISBN",
                                    value = ApiExamples.DUPLICATE_ISBN_PROBLEM)))
    })
    public ResponseEntity<BookResponse> replaceBook(
            @Parameter(description = "Book ID.", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.replace(id, request));
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(
            summary = "Partially update a book",
            description = "Updates only fields with non-null values; omitted and null fields remain unchanged.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Partial book representation.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookPatchRequest.class),
                            examples = @ExampleObject(name = "Partial update", value = ApiExamples.PATCH_REQUEST))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book partially updated.",
                    content = {
                            @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = BookResponse.class),
                                    examples = @ExampleObject(name = "Patched book", value = ApiExamples.BOOK)),
                            @Content(mediaType = MediaType.APPLICATION_XML_VALUE,
                                    examples = @ExampleObject(name = "Patched book XML", value = ApiExamples.BOOK_XML))
                    }),
            @ApiResponse(responseCode = "400", description = "Invalid supplied fields or malformed JSON.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Validation errors",
                                    value = ApiExamples.VALIDATION_PROBLEM))),
            @ApiResponse(responseCode = "404", description = "Book does not exist.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Not found", value = ApiExamples.NOT_FOUND_PROBLEM))),
            @ApiResponse(responseCode = "409", description = "ISBN is already used by another book.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Duplicate ISBN",
                                    value = ApiExamples.DUPLICATE_ISBN_PROBLEM)))
    })
    public ResponseEntity<BookResponse> patchBook(
            @Parameter(description = "Book ID.", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody BookPatchRequest request) {
        return ResponseEntity.ok(bookService.patch(id, request));
    }

    @PostMapping("/{id}/borrow")
    @Operation(summary = "Borrow an available book",
            description = "Marks a book unavailable. Optionally supply the version from the latest representation.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book borrowed."),
            @ApiResponse(responseCode = "404", description = "Book does not exist."),
            @ApiResponse(responseCode = "409", description = "Book is unavailable or its version is stale.")
    })
    public ResponseEntity<BookResponse> borrowBook(
            @PathVariable Long id,
            @RequestParam(required = false) Long version) {
        return ResponseEntity.ok(bookService.borrow(id, version));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book", description = "Deletes the identified book and returns no content.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted."),
            @ApiResponse(responseCode = "400", description = "Book ID must be numeric.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Invalid ID",
                                    value = ApiExamples.INVALID_BOOK_ID_PROBLEM))),
            @ApiResponse(responseCode = "404", description = "Book does not exist.",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ApiProblemDetail.class),
                            examples = @ExampleObject(name = "Not found", value = ApiExamples.NOT_FOUND_PROBLEM)))
    })
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "Book ID.", example = "1") @PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
