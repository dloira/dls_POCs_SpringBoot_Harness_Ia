package com.tti.springboot.webapp.springboot_api_rest.book.infrastructure.web.dto;

import com.tti.springboot.webapp.springboot_api_rest.book.domain.Book;

import java.math.BigDecimal;

public record BookResponse(Long id, String title, String isbn, int publicationYear,
                           BigDecimal price, Long authorId) {

    public static BookResponse from(Book book) {
        return new BookResponse(book.id(), book.title(), book.isbn(), book.publicationYear(),
                book.price(), book.authorId());
    }
}
