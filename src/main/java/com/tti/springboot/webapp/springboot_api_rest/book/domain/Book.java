package com.tti.springboot.webapp.springboot_api_rest.book.domain;

import java.math.BigDecimal;

/**
 * Entidad de dominio: libro. Referencia a su autor mediante {@code authorId}.
 */
public record Book(Long id, String title, String isbn, int publicationYear, BigDecimal price, Long authorId) {

    public Book withId(Long newId) {
        return new Book(newId, title, isbn, publicationYear, price, authorId);
    }
}
