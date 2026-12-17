package com.tti.springboot.webapp.springboot_api_rest.author.infrastructure.web;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommand;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorCommandUseCase;
import com.tti.springboot.webapp.springboot_api_rest.author.application.port.in.AuthorQueryUseCase;
import com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception.BusinessRuleViolationException;
import com.tti.springboot.webapp.springboot_api_rest.shared.domain.exception.ResourceNotFoundException;
import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthorController.class)
class AuthorControllerTest {

    private static final String VALID_BODY = """
            {"name": "Isabel Allende", "nationality": "Chilena"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthorQueryUseCase queryUseCase;

    @MockitoBean
    private AuthorCommandUseCase commandUseCase;

    @Test
    void listReturnsAllAuthors() throws Exception {
        when(queryUseCase.findAll()).thenReturn(List.of(new Author(1L, "Isabel Allende", "Chilena")));

        mockMvc.perform(get("/api/v1/authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Isabel Allende"))
                .andExpect(jsonPath("$[0].nationality").value("Chilena"));
    }

    @Test
    void getByIdReturnsAuthor() throws Exception {
        when(queryUseCase.findById(1L)).thenReturn(new Author(1L, "Isabel Allende", "Chilena"));

        mockMvc.perform(get("/api/v1/authors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Isabel Allende"));
    }

    @Test
    void getByIdReturnsNotFoundProblemWhenMissing() throws Exception {
        when(queryUseCase.findById(99L)).thenThrow(new ResourceNotFoundException("Author", 99L));

        mockMvc.perform(get("/api/v1/authors/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Author with id 99 not found"));
    }

    @Test
    void createReturnsCreatedWithLocationHeader() throws Exception {
        when(commandUseCase.create(any(AuthorCommand.class)))
                .thenReturn(new Author(5L, "Isabel Allende", "Chilena"));

        mockMvc.perform(post("/api/v1/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/authors/5")))
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void createReturnsBadRequestWithFieldErrorsWhenInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "nationality": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.nationality").exists());
    }

    @Test
    void updateReturnsUpdatedAuthor() throws Exception {
        when(commandUseCase.update(eq(1L), any(AuthorCommand.class)))
                .thenReturn(new Author(1L, "Isabel Allende", "Chilena"));

        mockMvc.perform(put("/api/v1/authors/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateReturnsBadRequestWhenInvalid() throws Exception {
        mockMvc.perform(put("/api/v1/authors/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": " ", "nationality": "Chilena"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/authors/1"))
                .andExpect(status().isNoContent());

        verify(commandUseCase).delete(1L);
    }

    @Test
    void deleteReturnsConflictWhenAuthorHasBooks() throws Exception {
        doThrow(new BusinessRuleViolationException("Author with id 1 has books and cannot be deleted"))
                .when(commandUseCase).delete(1L);

        mockMvc.perform(delete("/api/v1/authors/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
