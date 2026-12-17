package com.tti.springboot.webapp.springboot_api_rest.book.infrastructure.persistence;

import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryBookRepositoryAdapterTest {

    private static final BigDecimal PRICE = new BigDecimal("9.99");

    private InMemoryBookRepositoryAdapter repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryBookRepositoryAdapter();
    }

    @Test
    void saveAssignsSequentialIdsToNewBooks() {
        Book first = repository.save(new Book(null, "Uno", "I-1", 2000, PRICE, 1L));
        Book second = repository.save(new Book(null, "Dos", "I-2", 2001, PRICE, 1L));

        assertThat(first.id()).isEqualTo(1L);
        assertThat(second.id()).isEqualTo(2L);
    }

    @Test
    void saveWithExistingIdReplacesBook() {
        repository.save(new Book(null, "Original", "I-1", 2000, PRICE, 1L));

        repository.save(new Book(1L, "Modificado", "I-1", 2000, PRICE, 1L));

        assertThat(repository.findById(1L))
                .hasValueSatisfying(book -> assertThat(book.title()).isEqualTo("Modificado"));
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    void findAllReturnsBooksOrderedById() {
        repository.save(new Book(null, "A", "I-1", 2000, PRICE, 1L));
        repository.save(new Book(null, "B", "I-2", 2000, PRICE, 2L));

        assertThat(repository.findAll()).extracting(Book::id).containsExactly(1L, 2L);
    }

    @Test
    void findByIdReturnsEmptyWhenMissingOrNull() {
        assertThat(repository.findById(10L)).isEmpty();
        assertThat(repository.findById(null)).isEmpty();
    }

    @Test
    void findByAuthorIdReturnsOnlyBooksOfThatAuthor() {
        repository.save(new Book(null, "A1", "I-1", 2000, PRICE, 1L));
        repository.save(new Book(null, "B1", "I-2", 2000, PRICE, 2L));
        repository.save(new Book(null, "A2", "I-3", 2000, PRICE, 1L));

        assertThat(repository.findByAuthorId(1L)).extracting(Book::title).containsExactly("A1", "A2");
        assertThat(repository.findByAuthorId(3L)).isEmpty();
    }

    @Test
    void existsByAuthorIdReflectsStoredBooks() {
        repository.save(new Book(null, "A1", "I-1", 2000, PRICE, 1L));

        assertThat(repository.existsByAuthorId(1L)).isTrue();
        assertThat(repository.existsByAuthorId(2L)).isFalse();
    }

    @Test
    void deleteByIdRemovesBook() {
        Book saved = repository.save(new Book(null, "A", "I-1", 2000, PRICE, 1L));

        repository.deleteById(saved.id());

        assertThat(repository.findById(saved.id())).isEmpty();
    }

    @Test
    void deleteByIdWithNullIdDoesNothing() {
        repository.save(new Book(null, "A", "I-1", 2000, PRICE, 1L));

        repository.deleteById(null);

        assertThat(repository.findAll()).hasSize(1);
    }
}
