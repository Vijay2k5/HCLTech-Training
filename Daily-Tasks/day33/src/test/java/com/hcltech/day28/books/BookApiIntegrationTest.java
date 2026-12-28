package com.hcltech.day28.books;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.hcltech.day28.books.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookApiIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private BookService bookService;
    @Autowired private PlatformTransactionManager transactionManager;

    @BeforeEach
    void clearBooks() {
        jdbcTemplate.execute("DELETE FROM books");
        jdbcTemplate.execute("DELETE FROM authors");
        jdbcTemplate.execute("ALTER TABLE books ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE authors ALTER COLUMN id RESTART WITH 1");
    }

    @Test
    void createReturns201LocationAndCanBeRead() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000002", "The Left Hand of Darkness",
                                "Ursula K. Le Guin", "Science Fiction", true)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/books/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("9780000000002"));

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Left Hand of Darkness"));
    }

    @Test
    void searchFiltersAndPutReplacesBook() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000019", "A Wizard of Earthsea",
                                "Ursula K. Le Guin", "Fantasy", true)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000026", "The Dispossessed",
                                "Ursula K. Le Guin", "Science Fiction", false)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/books")
                        .param("author", "ursula")
                        .param("category", "fantasy")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("A Wizard of Earthsea"));

        mockMvc.perform(get("/api/v1/books").param("author", "URSULA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(put("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000019", "A Wizard of Earthsea",
                                "Ursula K. Le Guin", "Fantasy", false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void duplicateIsbnReturns409AndInvalidRequestReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000033", "Book One", "Author", "Fiction", true)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000033", "Book Two", "Author", "Fiction", true)))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("already exists")));

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "isbn": "9780000000001",
                                  "title": "Missing fields",
                                  "author": "Author",
                                  "category": "Fiction",
                                  "available": true
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("isbn")));
    }

    @Test
    void deleteReturns204AndDeletedBookReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000040", "Temporary Book", "Author", "Fiction", true)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/v1/books/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Book not found: 1"));
    }

    @Test
    void patchChangesOnlySuppliedFieldsAndBooksAreNestedUnderAuthorId() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000057", "Original title", "Author One", "Fiction", true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.authorId").value(1));

        mockMvc.perform(patch("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Revised title\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Revised title"))
                .andExpect(jsonPath("$.isbn").value("9780000000057"))
                .andExpect(jsonPath("$.author").value("Author One"))
                .andExpect(jsonPath("$.category").value("Fiction"))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.authorId").value(1));

        mockMvc.perform(get("/api/v1/authors/1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Revised title"));
    }

    @Test
    void changingBookAuthorUpdatesBothSidesOfTheRelationship() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000125", "Transferred Book",
                                "Author One", "Fiction", true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.authorId").value(1));

        mockMvc.perform(patch("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Author Two\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorId").value(2));

        mockMvc.perform(get("/api/v1/authors/1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/v1/authors/2/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].author").value("Author Two"));
    }

    @Test
    void getSupportsJsonAndXmlAndUnknownAuthorReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000064", "Negotiated title", "Author Two", "History", false)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Negotiated title"));

        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<title>Negotiated title</title>")));

        mockMvc.perform(get("/api/v1/books").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<List><item>")));

        mockMvc.perform(get("/api/v1/authors/999/books"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Author not found: 999"));
    }

    @Test
    void openApiSpecificationIsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.openapi").value("3.0.1"))
                .andExpect(jsonPath("$.servers[0].url").value("/"))
                .andExpect(content().string(containsString("/api/v1/books/{id}")))
                .andExpect(content().string(containsString("/api/v1/books/page")))
                .andExpect(content().string(containsString("/api/v1/books/{id}/borrow")))
                .andExpect(content().string(containsString("/api/v1/authors/{authorId}/books")))
                .andExpect(content().string(containsString("\"summary\":\"Search books\"")))
                .andExpect(content().string(containsString("\"summary\":\"Create a book\"")))
                .andExpect(content().string(containsString("\"summary\":\"Partially update a book\"")))
                .andExpect(content().string(containsString("application/problem+json")));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void invalidIsbnAndOtherFieldErrorsReturnProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON, MediaType.APPLICATION_PROBLEM_JSON)
                        .content(bookJson("9780000000001", "", "Author", "Fiction", true)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.instance").value("/api/v1/books"))
                .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("isbn", "title")));

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("0306406152", "ISBN-10 book", "Author", "Fiction", true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value("0306406152"));
    }

    @Test
    void malformedJsonAndInvalidPathIdsReturnProblemDetailInsteadOfServerErrors() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("requestBody"));

        mockMvc.perform(get("/api/v1/books/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("id"));
    }

    @Test
    void pageEndpointSortsBooksAndReturnsFilteredCount() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000071", "Alpha", "Author", "Fiction", true)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000088", "Zulu", "Author", "Fiction", true)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/books/page")
                        .param("page", "0")
                        .param("size", "1")
                        .param("sort", "title,desc")
                        .param("author", "author"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Zulu"))
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.page.totalPages").value(2))
                .andExpect(jsonPath("$.page.number").value(0));
    }

    @Test
    void staleBookVersionReturns409AndPreservesCurrentChanges() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000095", "Original", "Author", "Fiction", true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.version").value(0));

        mockMvc.perform(patch("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Current\",\"version\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(patch("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Stale\",\"version\":0}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Current"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void borrowParticipatesInTransactionAndRollsBackWhenTheOuterOperationFails() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000101", "Borrowable", "Author", "Fiction", true)))
                .andExpect(status().isCreated());

        TransactionTemplate transactions = new TransactionTemplate(transactionManager);
        assertThrows(IllegalStateException.class, () -> transactions.execute(status -> {
            bookService.borrow(1L, 0L);
            throw new IllegalStateException("Simulated failure after borrowing");
        }));

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    void borrowMarksBookUnavailableAndRejectsSecondBorrow() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000118", "Borrowable", "Author", "Fiction", true)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/books/1/borrow").param("version", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(post("/api/v1/books/1/borrow").param("version", "1"))
                .andExpect(status().isConflict());
    }

    private String bookJson(String isbn, String title, String author, String category, boolean available) {
        return """
                {
                  "isbn": "%s",
                  "title": "%s",
                  "author": "%s",
                  "category": "%s",
                  "available": %s
                }
                """.formatted(isbn, title, author, category, available);
    }
}
