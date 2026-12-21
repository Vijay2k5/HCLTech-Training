package com.hcltech.day28.books;

import com.hcltech.day28.books.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookApiIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private BookRepository bookRepository;

    @BeforeEach
    void clearBooks() {
        bookRepository.deleteAll();
    }

    @Test
    void createReturns201LocationAndCanBeRead() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000001", "The Left Hand of Darkness",
                                "Ursula K. Le Guin", "Science Fiction", true)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/books/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("9780000000001"));

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Left Hand of Darkness"));
    }

    @Test
    void searchFiltersAndPutReplacesBook() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000002", "A Wizard of Earthsea",
                                "Ursula K. Le Guin", "Fantasy", true)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000003", "The Dispossessed",
                                "Ursula K. Le Guin", "Science Fiction", false)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/books")
                        .param("author", "ursula")
                        .param("category", "fantasy")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("A Wizard of Earthsea"));

        mockMvc.perform(put("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000002", "A Wizard of Earthsea",
                                "Ursula K. Le Guin", "Fantasy", false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void duplicateIsbnReturns409AndInvalidRequestReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000004", "Book One", "Author", "Fiction", true)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000004", "Book Two", "Author", "Fiction", true)))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("already exists")));

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "isbn": "",
                                  "title": "Missing fields",
                                  "author": "Author",
                                  "category": "Fiction",
                                  "available": true
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteReturns204AndDeletedBookReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000005", "Temporary Book", "Author", "Fiction", true)))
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
                        .content(bookJson("9780000000006", "Original title", "Author One", "Fiction", true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.authorId").value(1));

        mockMvc.perform(patch("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Revised title\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Revised title"))
                .andExpect(jsonPath("$.isbn").value("9780000000006"))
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
    void getSupportsJsonAndXmlAndUnknownAuthorReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("9780000000007", "Negotiated title", "Author Two", "History", false)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Negotiated title"));

        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<title>Negotiated title</title>")));

        mockMvc.perform(get("/api/v1/authors/999/books"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Author not found: 999"));
    }

    @Test
    void openApiSpecificationIsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("/api/v1/books/{id}")))
                .andExpect(content().string(containsString("/api/v1/authors/{authorId}/books")));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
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
