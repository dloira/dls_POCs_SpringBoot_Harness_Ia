package com.tti.springboot.webapp.springboot_api_rest.author.infrastructure.persistence;

import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryAuthorRepositoryAdapterTest {

    private InMemoryAuthorRepositoryAdapter repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAuthorRepositoryAdapter();
    }

    @Test
    void saveAssignsSequentialIdsToNewAuthors() {
        Author first = repository.save(new Author(null, "Primero", "Pais"));
        Author second = repository.save(new Author(null, "Segundo", "Pais"));

        assertThat(first.id()).isEqualTo(1L);
        assertThat(second.id()).isEqualTo(2L);
    }

    @Test
    void saveWithExistingIdReplacesAuthor() {
        repository.save(new Author(null, "Original", "Pais"));

        repository.save(new Author(1L, "Modificado", "Otro"));

        assertThat(repository.findById(1L))
                .hasValueSatisfying(author -> assertThat(author.name()).isEqualTo("Modificado"));
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    void findAllReturnsAuthorsOrderedById() {
        repository.save(new Author(null, "A", "Pais"));
        repository.save(new Author(null, "B", "Pais"));
        repository.save(new Author(null, "C", "Pais"));

        assertThat(repository.findAll()).extracting(Author::id).containsExactly(1L, 2L, 3L);
    }

    @Test
    void findByIdReturnsEmptyWhenMissingOrNull() {
        assertThat(repository.findById(10L)).isEmpty();
        assertThat(repository.findById(null)).isEmpty();
    }

    @Test
    void deleteByIdRemovesAuthor() {
        Author saved = repository.save(new Author(null, "A", "Pais"));

        repository.deleteById(saved.id());

        assertThat(repository.findById(saved.id())).isEmpty();
    }

    @Test
    void deleteByIdWithNullIdDoesNothing() {
        repository.save(new Author(null, "A", "Pais"));

        repository.deleteById(null);

        assertThat(repository.findAll()).hasSize(1);
    }
}
