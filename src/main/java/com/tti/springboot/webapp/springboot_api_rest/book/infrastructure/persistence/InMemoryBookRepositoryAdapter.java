package com.tti.springboot.webapp.springboot_api_rest.book.infrastructure.persistence;

import com.tti.springboot.webapp.springboot_api_rest.book.application.port.out.BookRepositoryPort;
import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

/**
 * Adaptador de salida: almacena los libros en memoria (sin base de datos).
 */
@Repository
public class InMemoryBookRepositoryAdapter implements BookRepositoryPort {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public List<Book> findAll() {
        return sortedValues(store.values().stream());
    }

    @Override
    public Optional<Book> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Book> findByAuthorId(Long authorId) {
        return sortedValues(store.values().stream()
                .filter(book -> Objects.equals(book.authorId(), authorId)));
    }

    @Override
    public boolean existsByAuthorId(Long authorId) {
        return store.values().stream()
                .anyMatch(book -> Objects.equals(book.authorId(), authorId));
    }

    @Override
    public Book save(Book book) {
        Long id = book.id() != null ? book.id() : sequence.incrementAndGet();
        Book saved = book.withId(id);
        store.put(id, saved);
        return saved;
    }

    @Override
    public void deleteById(Long id) {
        if (id != null) {
            store.remove(id);
        }
    }

    private static List<Book> sortedValues(Stream<Book> books) {
        return books.sorted(Comparator.comparing(Book::id)).toList();
    }
}
