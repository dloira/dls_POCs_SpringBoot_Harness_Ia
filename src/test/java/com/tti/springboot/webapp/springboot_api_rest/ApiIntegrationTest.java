package com.tti.springboot.webapp.springboot_api_rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integracion: arranca el contexto completo y comprueba los datos de ejemplo
 * y las reglas de negocio a traves de HTTP.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void dummyAuthorsAreServedOnStartup() throws Exception {
        mockMvc.perform(get("/api/v1/authors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gabriel García Márquez"));
    }

    @Test
    void dummyBooksAreFilteredByAuthor() throws Exception {
        mockMvc.perform(get("/api/v1/books").param("authorId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Cien años de soledad"))
                .andExpect(jsonPath("$[1].title").value("El amor en los tiempos del cólera"));
    }

    @Test
    void authorWithBooksCannotBeDeleted() throws Exception {
        mockMvc.perform(delete("/api/v1/authors/1"))
                .andExpect(status().isConflict());
    }

    @Test
    void bookCanBeCreatedAndDeletedThroughHttp() throws Exception {
        String body = """
                {
                  "title": "Libro temporal",
                  "isbn": "978-9999999999",
                  "publicationYear": 2020,
                  "price": 5.00,
                  "authorId": 2
                }
                """;

        String location = mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());
    }
}
