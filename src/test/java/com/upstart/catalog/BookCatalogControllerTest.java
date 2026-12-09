package com.upstart.catalog;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookCatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointReturnsUpStatusDto() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("book-catalog-service"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void listBooksReturnsDtosWithoutExposingInternalEntityFields() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[0].author").value("Robert C. Martin"))
                .andExpect(jsonPath("$[0].internalCostCents").doesNotExist())
                .andExpect(jsonPath("$[0].supplierNotes").doesNotExist())
                .andExpect(jsonPath("$[0].borrowerEmail").doesNotExist())
                .andExpect(jsonPath("$[0].createdAt").doesNotExist());
    }

    @Test
    void listBooksFiltersByAuthorQueryParam() throws Exception {
        mockMvc.perform(get("/api/books").param("author", "kleppmann"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Designing Data-Intensive Applications"));
    }

    @Test
    void getBookByIdReturnsBookDto() throws Exception {
        mockMvc.perform(get("/api/books/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.isbn").value("978-1449373320"))
                .andExpect(jsonPath("$.internalCostCents").doesNotExist());
    }

    @Test
    void getMissingBookReturns404ErrorDto() throws Exception {
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/api/books/999"))
                .andExpect(jsonPath("$.message").value("Book with id 999 was not found"));
    }

    @Test
    void createBookReturns201AndBookDto() throws Exception {
        String payload = """
                {
                  "title": "Effective Java",
                  "author": "Joshua Bloch",
                  "isbn": "978-0134685991",
                  "publishedYear": 2018,
                  "available": true
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"))
                .andExpect(jsonPath("$.internalCostCents").doesNotExist());
    }

    @Test
    void createBookRejectsDuplicateIsbnWith409ConflictJson() throws Exception {
        String duplicateIsbnPayload = """
                {
                  "title": "Clean Code Copy",
                  "author": "Robert C. Martin",
                  "isbn": "978-0132350884",
                  "publishedYear": 2008
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateIsbnPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("A book with ISBN 978-0132350884 already exists"));
    }

    @Test
    void createBookRejectsInvalidInputWithStructuredFieldErrors() throws Exception {
        String invalidPayload = """
                {
                  "title": "",
                  "author": "A",
                  "isbn": "bad-isbn!",
                  "publishedYear": 1200
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/books"))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("title")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("author")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("isbn")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("publishedYear")));
    }

    @Test
    void borrowAndReturnWorkflowValidatesBodyAndState() throws Exception {
        String validBorrow = """
                {
                  "borrowerEmail": "reader@example.com",
                  "days": 14
                }
                """;

        mockMvc.perform(post("/api/books/1/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBorrow))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.borrowerEmail").value("reader@example.com"))
                .andExpect(jsonPath("$.loanDays").value(14))
                .andExpect(jsonPath("$.dueDate").isNotEmpty());

        mockMvc.perform(post("/api/books/1/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBorrow))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(post("/api/books/1/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void borrowRejectsInvalidRequestBodyWithFieldErrors() throws Exception {
        String invalidBorrow = """
                {
                  "borrowerEmail": "not-an-email",
                  "days": 60
                }
                """;

        mockMvc.perform(post("/api/books/1/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBorrow))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("borrowerEmail")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("days")));
    }

    @Test
    void malformedJsonAndInvalidPathTypeReturn400Json() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed JSON request body or invalid field format"));

        mockMvc.perform(get("/api/books/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid value 'not-a-number' for parameter 'id'"));
    }
}
