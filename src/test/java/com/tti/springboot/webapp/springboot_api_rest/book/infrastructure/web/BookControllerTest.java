package com.tti.springboot.webapp.springboot_api_rest.book.infrastructure.web;

import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommand;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.book.application.port.in.BookQueryUseCase;
import com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception.ResourceNotFoundException;
import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    private static final BigDecimal PRICE = new BigDecimal("18.50");

    private static final String VALID_BODY = """
            {
              "title": "Cien años de soledad",
              "isbn": "978-0000000001",
              "publicationYear": 1967,
              "price": 18.50,
              "authorId": 1
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookQueryUseCase queryUseCase;

    @MockitoBean
    private BookCommandUseCase commandUseCase;

    @Test
    void listReturnsAllBooksWhenNoAuthorFilter() throws Exception {
        when(queryUseCase.findAll()).thenReturn(List.of(book(1L, 1L)));

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Cien años de soledad"))
                .andExpect(jsonPath("$[0].authorId").value(1));
    }

    @Test
    void listFiltersBooksByAuthorWhenParamProvided() throws Exception {
        when(queryUseCase.findByAuthorId(1L)).thenReturn(List.of(book(1L, 1L)));

        mockMvc.perform(get("/api/v1/books").param("authorId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(queryUseCase).findByAuthorId(1L);
    }

    @Test
    void getByIdReturnsBook() throws Exception {
        when(queryUseCase.findById(1L)).thenReturn(book(1L, 1L));

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationYear").value(1967))
                .andExpect(jsonPath("$.price").value(18.50));
    }

    @Test
    void getByIdReturnsNotFoundProblemWhenMissing() throws Exception {
        when(queryUseCase.findById(42L)).thenThrow(new ResourceNotFoundException("Book", 42L));

        mockMvc.perform(get("/api/v1/books/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Book with id 42 not found"));
    }

    @Test
    void createReturnsCreatedWithLocationHeader() throws Exception {
        when(commandUseCase.create(any(BookCommand.class))).thenReturn(book(7L, 1L));

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/books/7")))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void createReturnsBadRequestWithFieldErrorsWhenInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "isbn": "",
                                  "publicationYear": 1000,
                                  "price": -1,
                                  "authorId": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.isbn").exists())
                .andExpect(jsonPath("$.errors.publicationYear").exists())
                .andExpect(jsonPath("$.errors.price").exists())
                .andExpect(jsonPath("$.errors.authorId").exists());
    }

    @Test
    void updateReturnsUpdatedBook() throws Exception {
        when(commandUseCase.update(eq(1L), any(BookCommand.class))).thenReturn(book(1L, 1L));

        mockMvc.perform(put("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/books/1"))
                .andExpect(status().isNoContent());

        verify(commandUseCase).delete(1L);
    }

    private static Book book(Long id, Long authorId) {
        return new Book(id, "Cien años de soledad", "978-0000000001", 1967, PRICE, authorId);
    }
}
