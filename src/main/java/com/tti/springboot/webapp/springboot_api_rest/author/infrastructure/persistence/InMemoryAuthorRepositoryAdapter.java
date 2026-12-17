package com.tti.springboot.webapp.springboot_api_rest.author.infrastructure.persistence;

import com.tti.springboot.webapp.springboot_api_rest.author.application.port.out.AuthorRepositoryPort;
import com.tti.springboot.webapp.springboot_api_rest.author.domain.Author;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Adaptador de salida: almacena los autores en memoria (sin base de datos).
 */
@Repository
public class InMemoryAuthorRepositoryAdapter implements AuthorRepositoryPort {

    private final Map<Long, Author> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public List<Author> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Author::id))
                .toList();
    }

    @Override
    public Optional<Author> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Author save(Author author) {
        Long id = author.id() != null ? author.id() : sequence.incrementAndGet();
        Author saved = author.withId(id);
        store.put(id, saved);
        return saved;
    }

    @Override
    public void deleteById(Long id) {
        if (id != null) {
            store.remove(id);
        }
    }
}
